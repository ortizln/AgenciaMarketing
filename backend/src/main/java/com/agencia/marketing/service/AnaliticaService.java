package com.agencia.marketing.service;

import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Gasto;
import com.agencia.marketing.entity.Pago;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.ProyectoServicio;
import com.agencia.marketing.entity.RegistroTiempo;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.repository.ClienteRepository;
import com.agencia.marketing.repository.GastoRepository;
import com.agencia.marketing.repository.PagoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.ProyectoServicioRepository;
import com.agencia.marketing.repository.RegistroTiempoRepository;
import com.agencia.marketing.repository.TareaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class AnaliticaService {

    private static final LocalDate FECHA_MIN = LocalDate.of(2000, 1, 1);

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private GastoRepository gastoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ProyectoServicioRepository proyectoServicioRepository;

    @Autowired
    private RegistroTiempoRepository registroTiempoRepository;

    @Autowired
    private TareaRepository tareaRepository;

    // ===== SERIE TEMPORAL (ingresos vs gastos vs rentabilidad) =====
    public List<Map<String, Object>> serieTemporal(LocalDate desde, LocalDate hasta, String periodo) {
        return serieTemporal(desde, hasta, periodo, null);
    }

    public List<Map<String, Object>> serieTemporal(LocalDate desde, LocalDate hasta, String periodo, Long proyectoId) {
        LocalDate desdeOk = desde != null ? desde : FECHA_MIN;
        LocalDate hastaOk = hasta != null ? hasta : LocalDate.now();
        String periodoNorm = normalizarPeriodo(periodo);

        TreeMap<String, double[]> acumulado = new TreeMap<>();

        List<Pago> pagos;
        if (proyectoId != null) {
            pagos = pagoRepository.findByProyectoId(proyectoId);
        } else {
            pagos = pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE);
        }
        for (Pago p : pagos) {
            if (p.getTipoMovimiento() != Pago.TipoMovimiento.COBRO_CLIENTE) {
                continue;
            }
            double monto = p.getMontoPagado() != null ? p.getMontoPagado() : 0.0;
            if (monto <= 0) {
                continue;
            }
            LocalDate fecha = fechaPago(p);
            if (fecha == null || fecha.isBefore(desdeOk) || fecha.isAfter(hastaOk)) {
                continue;
            }
            String key = clavePeriodo(fecha, periodoNorm);
            acumulado.computeIfAbsent(key, k -> new double[2])[0] += monto;
        }

        List<Gasto> gastos;
        if (proyectoId != null) {
            gastos = gastoRepository.findByProyectoIdOrderByFechaDesc(proyectoId).stream()
                    .filter(g -> g.getFecha() != null
                            && !g.getFecha().isBefore(desdeOk) && !g.getFecha().isAfter(hastaOk))
                    .collect(Collectors.toList());
        } else {
            gastos = gastoRepository.findByFechaBetweenOrderByFechaDesc(desdeOk, hastaOk);
        }
        for (Gasto g : gastos) {
            if (g.getMonto() == null) {
                continue;
            }
            String key = clavePeriodo(g.getFecha(), periodoNorm);
            acumulado.computeIfAbsent(key, k -> new double[2])[1] += g.getMonto();
        }

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Map.Entry<String, double[]> e : acumulado.entrySet()) {
            double[] v = e.getValue();
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("periodo", e.getKey());
            fila.put("ingresos", redondear(v[0]));
            fila.put("gastos", redondear(v[1]));
            fila.put("rentabilidad", redondear(v[0] - v[1]));
            resultado.add(fila);
        }
        return resultado;
    }

    // ===== TAREAS POR ESTADO =====
    public List<Map<String, Object>> tareasPorEstado(LocalDate desde, LocalDate hasta) {
        LocalDate desdeOk = desde != null ? desde : FECHA_MIN;
        LocalDate hastaOk = hasta != null ? hasta : LocalDate.now();
        LocalDate ahora = LocalDate.now();

        List<Tarea> tareas = tareaRepository.findAll().stream()
                .filter(t -> t.getFechaCreacion() != null)
                .filter(t -> {
                    LocalDate fc = t.getFechaCreacion().toLocalDate();
                    return !fc.isBefore(desdeOk) && !fc.isAfter(hastaOk);
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Tarea.Estado estado : Tarea.Estado.values()) {
            List<Tarea> delEstado = tareas.stream()
                    .filter(t -> t.getEstado() == estado)
                    .collect(Collectors.toList());
            double promedioDias = 0.0;
            if (!delEstado.isEmpty()) {
                long sumaDias = 0;
                for (Tarea t : delEstado) {
                    LocalDate inicio = t.getFechaCreacion().toLocalDate();
                    LocalDate fin = t.getFechaLimite() != null && !t.getFechaLimite().isAfter(ahora)
                            ? t.getFechaLimite() : ahora;
                    sumaDias += ChronoUnit.DAYS.between(inicio, fin);
                }
                promedioDias = (double) sumaDias / delEstado.size();
            }
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("estado", estado.name());
            fila.put("total", delEstado.size());
            fila.put("promedioDias", redondear(promedioDias));
            resultado.add(fila);
        }
        return resultado;
    }

    // ===== TOP SERVICIOS POR RENTABILIDAD =====
    public List<Map<String, Object>> topServiciosRentabilidad(int limite) {
        int limiteOk = limite > 0 ? limite : 10;

        Map<Long, Double> totalHorasPorProyecto = new HashMap<>();
        Map<Long, Integer> countPorProyecto = new HashMap<>();
        for (ProyectoServicio ps : proyectoServicioRepository.findAll()) {
            if (ps.getProyecto() == null || ps.getServicio() == null) {
                continue;
            }
            Long pid = ps.getProyecto().getId();
            totalHorasPorProyecto.merge(pid, horasEstimadas(ps), Double::sum);
            countPorProyecto.merge(pid, 1, Integer::sum);
        }

        Map<Long, Double> ingresosPorProyecto = new HashMap<>();
        Map<Long, Double> gastosPorProyecto = new HashMap<>();
        for (Long pid : totalHorasPorProyecto.keySet()) {
            ingresosPorProyecto.put(pid, ingresosProyecto(pid));
            gastosPorProyecto.put(pid, totalGastosProyecto(pid));
        }

        Map<Long, double[]> acumulado = new HashMap<>();
        Map<Long, String> nombres = new HashMap<>();
        for (ProyectoServicio ps : proyectoServicioRepository.findAll()) {
            if (ps.getProyecto() == null || ps.getServicio() == null) {
                continue;
            }
            Long pid = ps.getProyecto().getId();
            Long sid = ps.getServicio().getId();
            nombres.put(sid, ps.getServicio().getNombre());

            double horas = horasEstimadas(ps);
            double totalHoras = totalHorasPorProyecto.getOrDefault(pid, 0.0);
            double peso = totalHoras > 0
                    ? horas / totalHoras
                    : 1.0 / Math.max(1, countPorProyecto.getOrDefault(pid, 0));
            double costo = gastosPorProyecto.getOrDefault(pid, 0.0) * peso;

            double[] acc = acumulado.computeIfAbsent(sid, k -> new double[2]);
            acc[0] += ingresosPorProyecto.getOrDefault(pid, 0.0);
            acc[1] += costo;
        }

        List<Map<String, Object>> resultado = new ArrayList<>();
        acumulado.forEach((sid, acc) -> {
            double ingreso = acc[0];
            double costo = acc[1];
            double rentabilidad = ingreso - costo;
            double margen = ingreso > 0 ? (rentabilidad / ingreso) * 100.0 : 0.0;
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("servicioId", sid);
            fila.put("servicioNombre", nombres.getOrDefault(sid, ""));
            fila.put("ingresos", redondear(ingreso));
            fila.put("costos", redondear(costo));
            fila.put("rentabilidad", redondear(rentabilidad));
            fila.put("margenPct", redondear(margen));
            resultado.add(fila);
        });

        resultado.sort((a, b) -> Double.compare((Double) b.get("ingresos"), (Double) a.get("ingresos")));
        if (resultado.size() > limiteOk) {
            return new ArrayList<>(resultado.subList(0, limiteOk));
        }
        return resultado;
    }

    // ===== TICKET PROMEDIO =====
    public Map<String, Object> ticketPromedio(LocalDate desde, LocalDate hasta) {
        LocalDate desdeOk = desde != null ? desde : FECHA_MIN;
        LocalDate hastaOk = hasta != null ? hasta : LocalDate.now();

        double total = 0.0;
        int cantidad = 0;
        for (Pago p : pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE)) {
            double monto = p.getMontoPagado() != null ? p.getMontoPagado() : 0.0;
            if (monto <= 0) {
                continue;
            }
            LocalDate fecha = fechaPago(p);
            if (fecha == null || fecha.isBefore(desdeOk) || fecha.isAfter(hastaOk)) {
                continue;
            }
            total += monto;
            cantidad++;
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("promedio", cantidad > 0 ? redondear(total / cantidad) : 0.0);
        resultado.put("cantidad", cantidad);
        resultado.put("total", redondear(total));
        return resultado;
    }

    // ===== LEAD TIME (fechaCreacion -> fechaCumplimiento) =====
    public Map<String, Object> leadTime(LocalDate desde, LocalDate hasta) {
        LocalDate desdeOk = desde != null ? desde : FECHA_MIN;
        LocalDate hastaOk = hasta != null ? hasta : LocalDate.now();

        long sumaDias = 0;
        int cantidad = 0;
        for (Tarea t : tareaRepository.findAll()) {
            if (!Boolean.TRUE.equals(t.getCumplida())) {
                continue;
            }
            LocalDate fin = t.getFechaCumplimiento() != null ? t.getFechaCumplimiento() : LocalDate.now();
            if (fin.isBefore(desdeOk) || fin.isAfter(hastaOk)) {
                continue;
            }
            LocalDate inicio = t.getFechaCreacion() != null ? t.getFechaCreacion().toLocalDate() : fin;
            sumaDias += ChronoUnit.DAYS.between(inicio, fin);
            cantidad++;
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("promedioDias", cantidad > 0 ? redondear((double) sumaDias / cantidad) : 0.0);
        resultado.put("cantidad", cantidad);
        return resultado;
    }

    // ===== HORAS POR PROYECTO =====
    public List<Map<String, Object>> horasProyecto(LocalDate desde, LocalDate hasta) {
        LocalDate desdeOk = desde != null ? desde : FECHA_MIN;
        LocalDate hastaOk = hasta != null ? hasta : LocalDate.now();
        LocalDateTime inicio = desdeOk.atStartOfDay();
        LocalDateTime fin = hastaOk.plusDays(1).atStartOfDay();

        Map<Long, Double> horasRegistradas = new HashMap<>();
        for (RegistroTiempo rt : registroTiempoRepository.findByInicioBetweenOrderByInicioDesc(inicio, fin)) {
            if (rt.getTarea() == null || rt.getTarea().getProyecto() == null || rt.getMinutos() == null) {
                continue;
            }
            Long pid = rt.getTarea().getProyecto().getId();
            horasRegistradas.merge(pid, rt.getMinutos() / 60.0, Double::sum);
        }

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Proyecto proyecto : proyectoRepository.findAll()) {
            Long pid = proyecto.getId();
            double horasEst = 0.0;
            for (ProyectoServicio ps : proyectoServicioRepository.findByProyectoId(pid)) {
                horasEst += horasEstimadas(ps);
            }
            double horasReg = horasRegistradas.getOrDefault(pid, 0.0);
            if (horasEst <= 0 && horasReg <= 0) {
                continue;
            }
            double pct = horasEst > 0 ? (horasReg / horasEst) * 100.0 : 0.0;
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("proyectoId", pid);
            fila.put("proyectoNombre", proyecto.getNombre());
            fila.put("horasEstimadas", redondear(horasEst));
            fila.put("horasRegistradas", redondear(horasReg));
            fila.put("porcentajeAvance", redondear(pct));
            resultado.add(fila);
        }
        resultado.sort((a, b) -> Long.compare((Long) a.get("proyectoId"), (Long) b.get("proyectoId")));
        return resultado;
    }

    // ===== KPIS GLOBALES =====
    public Map<String, Object> kpis() {
        double facturado = 0.0;
        double cobrado = 0.0;
        double pendiente = 0.0;
        for (Pago p : pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE)) {
            facturado += p.getMontoTotal() != null ? p.getMontoTotal() : 0.0;
            cobrado += p.getMontoPagado() != null ? p.getMontoPagado() : 0.0;
            if (p.getEstado() != Pago.Estado.PAGADO && p.getEstado() != Pago.Estado.CANCELADO) {
                pendiente += p.getSaldoPendiente() != null ? p.getSaldoPendiente() : 0.0;
            }
        }

        double gastoTotal = 0.0;
        for (Gasto g : gastoRepository.findAll()) {
            gastoTotal += g.getMonto() != null ? g.getMonto() : 0.0;
        }

        long proyectosActivos = proyectoRepository.countByEstado(Proyecto.Estado.EN_PROGRESO);
        long tareasAprobadas = tareaRepository.countByEstado(Tarea.Estado.APROBADO);
        long totalTareas = tareaRepository.count();
        double tasaAprobacion = totalTareas > 0 ? (tareasAprobadas * 100.0 / totalTareas) : 0.0;

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("facturadoTotal", redondear(facturado));
        resultado.put("cobradoTotal", redondear(cobrado));
        resultado.put("pendientePorCobrar", redondear(pendiente));
        resultado.put("gastoTotal", redondear(gastoTotal));
        resultado.put("rentabilidadTotal", redondear(cobrado - gastoTotal));
        resultado.put("proyectosActivos", proyectosActivos);
        resultado.put("tareasAprobadas", tareasAprobadas);
        resultado.put("tasaAprobacion", redondear(tasaAprobacion));
        return resultado;
    }

    // ===== TOP CLIENTES =====
    public List<Map<String, Object>> topClientes(int limite) {
        int limiteOk = limite > 0 ? limite : 10;
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Cliente cliente : clienteRepository.findAll()) {
            double facturado = 0.0;
            double cobrado = 0.0;
            double pendiente = 0.0;
            for (Pago p : pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE)) {
                if (p.getCliente() == null || !p.getCliente().getId().equals(cliente.getId())) {
                    continue;
                }
                facturado += p.getMontoTotal() != null ? p.getMontoTotal() : 0.0;
                cobrado += p.getMontoPagado() != null ? p.getMontoPagado() : 0.0;
                if (p.getEstado() != Pago.Estado.PAGADO && p.getEstado() != Pago.Estado.CANCELADO) {
                    pendiente += p.getSaldoPendiente() != null ? p.getSaldoPendiente() : 0.0;
                }
            }
            int proyectos = proyectoRepository.findByClienteId(cliente.getId()).size();
            if (facturado <= 0 && proyectos <= 0) {
                continue;
            }
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("clienteId", cliente.getId());
            fila.put("clienteNombre", cliente.getNombreEmpresa());
            fila.put("facturado", redondear(facturado));
            fila.put("cobrado", redondear(cobrado));
            fila.put("pendiente", redondear(pendiente));
            fila.put("proyectos", proyectos);
            resultado.add(fila);
        }

        resultado.sort((a, b) -> Double.compare((Double) b.get("facturado"), (Double) a.get("facturado")));
        if (resultado.size() > limiteOk) {
            return new ArrayList<>(resultado.subList(0, limiteOk));
        }
        return resultado;
    }

    // ===== UTILIDADES =====
    private LocalDate fechaPago(Pago p) {
        if (p.getFechaUltimoAbono() != null) {
            return p.getFechaUltimoAbono();
        }
        if (p.getFechaCreacion() != null) {
            return p.getFechaCreacion().toLocalDate();
        }
        return null;
    }

    private String normalizarPeriodo(String periodo) {
        if (periodo == null || periodo.isBlank()) {
            return "MES";
        }
        String p = periodo.toUpperCase();
        if (!p.equals("MES") && !p.equals("SEMANA") && !p.equals("DIA")) {
            throw new RuntimeException("Periodo no válido: use MES, SEMANA o DIA");
        }
        return p;
    }

    private String clavePeriodo(LocalDate fecha, String periodo) {
        switch (periodo) {
            case "DIA":
                return fecha.toString();
            case "SEMANA":
                WeekFields wf = WeekFields.ISO;
                int year = fecha.get(wf.weekBasedYear());
                int week = fecha.get(wf.weekOfWeekBasedYear());
                return String.format("%04d-W%02d", year, week);
            case "MES":
            default:
                return String.format("%04d-%02d", fecha.getYear(), fecha.getMonthValue());
        }
    }

    private double horasEstimadas(ProyectoServicio ps) {
        if (ps.getHorasEstimadas() != null) {
            return ps.getHorasEstimadas();
        }
        if (ps.getServicio() != null && ps.getServicio().getHorasEstimadas() != null) {
            return ps.getServicio().getHorasEstimadas();
        }
        return 0.0;
    }

    private double ingresosProyecto(Long proyectoId) {
        double total = 0.0;
        for (Pago p : pagoRepository.findByProyectoId(proyectoId)) {
            if (p.getTipoMovimiento() == Pago.TipoMovimiento.COBRO_CLIENTE && p.getMontoPagado() != null) {
                total += p.getMontoPagado();
            }
        }
        return total;
    }

    private double totalGastosProyecto(Long proyectoId) {
        Double total = gastoRepository.totalPorProyecto(proyectoId);
        return total != null ? total : 0.0;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}