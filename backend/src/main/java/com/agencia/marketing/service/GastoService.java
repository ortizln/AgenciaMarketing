package com.agencia.marketing.service;

import com.agencia.marketing.dto.GastoDTO;
import com.agencia.marketing.entity.Gasto;
import com.agencia.marketing.entity.Pago;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.GastoRepository;
import com.agencia.marketing.repository.PagoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GastoService {

    @Autowired
    private GastoRepository gastoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    // ===== CONSULTAS =====
    public List<GastoDTO> listar() {
        return gastoRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GastoDTO> listarPorProyecto(Long proyectoId) {
        return gastoRepository.findByProyectoIdOrderByFechaDesc(proyectoId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GastoDTO> listarPorCategoria(String categoria) {
        return gastoRepository.findByCategoriaOrderByFechaDesc(Gasto.Categoria.valueOf(categoria)).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GastoDTO> listarPorFechaBetween(LocalDate inicio, LocalDate fin) {
        return gastoRepository.findByFechaBetweenOrderByFechaDesc(inicio, fin).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ===== MUTACIONES =====
    @Transactional
    public GastoDTO crear(GastoDTO dto) {
        validar(dto);
        Gasto gasto = new Gasto();
        aplicarDto(gasto, dto);
        gasto.setUsuario(usuarioActual());
        gasto.setAgencia(resolverAgencia());
        gasto.setFechaCreacion(LocalDate.now().atStartOfDay());

        gasto = gastoRepository.save(gasto);
        auditoriaService.registrar("CREAR_GASTO", "GASTO", gasto.getId(),
                "Gasto: " + gasto.getCategoria() + " - " + gasto.getDescripcion() + " - " + gasto.getMonto());
        return convertToDTO(gasto);
    }

    @Transactional
    public GastoDTO actualizar(Long id, GastoDTO dto) {
        Gasto gasto = getGastoEntityById(id);
        validar(dto);
        aplicarDto(gasto, dto);

        gasto = gastoRepository.save(gasto);
        auditoriaService.registrar("ACTUALIZAR_GASTO", "GASTO", gasto.getId(),
                "Gasto actualizado: " + gasto.getDescripcion() + " - " + gasto.getMonto());
        return convertToDTO(gasto);
    }

    @Transactional
    public void eliminar(Long id) {
        Gasto gasto = getGastoEntityById(id);
        String descripcion = gasto.getDescripcion();
        gastoRepository.delete(gasto);
        auditoriaService.registrar("ELIMINAR_GASTO", "GASTO", id, "Gasto eliminado: " + descripcion);
    }

    // ===== REPORTES FINANCIEROS =====
    public Double totalGastosPorProyecto(Long proyectoId) {
        return gastoRepository.totalPorProyecto(proyectoId);
    }

    public Double totalGastosPorFechaBetween(LocalDate inicio, LocalDate fin) {
        return gastoRepository.totalPorFechaBetween(inicio, fin);
    }

    public Double totalGastosPorCategoriaAndFecha(LocalDate inicio, LocalDate fin, String categoria) {
        return gastoRepository.totalPorCategoriaAndFechaBetween(Gasto.Categoria.valueOf(categoria), inicio, fin);
    }

    public Double totalGastosAgenciaSinProyecto() {
        Usuario agencia = resolverAgencia();
        if (agencia == null) {
            return 0.0;
        }
        return gastoRepository.totalPorAgenciaAndProyectoIsNull(agencia.getId());
    }

    public Map<String, Object> resumenFinancieroProyecto(Long proyectoId) {
        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        double ingresoTotal = 0.0;
        for (Pago pago : pagoRepository.findByProyectoId(proyectoId)) {
            if (pago.getTipoMovimiento() == Pago.TipoMovimiento.COBRO_CLIENTE
                    && pago.getMontoPagado() != null) {
                ingresoTotal += pago.getMontoPagado();
            }
        }
        double costoTotal = gastoRepository.totalPorProyecto(proyectoId);
        double rentabilidad = ingresoTotal - costoTotal;
        double margen = ingresoTotal > 0 ? (rentabilidad / ingresoTotal) * 100.0 : 0.0;

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("proyectoId", proyectoId);
        resumen.put("proyectoNombre", proyecto.getNombre());
        resumen.put("ingresoTotal", redondear(ingresoTotal));
        resumen.put("costoTotal", redondear(costoTotal));
        resumen.put("rentabilidad", redondear(rentabilidad));
        resumen.put("margenPorcentaje", redondear(margen));
        return resumen;
    }

    public List<Map<String, Object>> cuentasPorCobrar() {
        Map<Long, Double> pendientes = new HashMap<>();
        Map<Long, String> nombres = new HashMap<>();

        pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE).stream()
                .filter(p -> p.getEstado() != Pago.Estado.PAGADO)
                .filter(p -> p.getEstado() != Pago.Estado.CANCELADO)
                .filter(p -> p.getCliente() != null)
                .forEach(p -> {
                    Long clienteId = p.getCliente().getId();
                    nombres.put(clienteId, p.getCliente().getNombreEmpresa());
                    double pendiente = p.getSaldoPendiente() != null ? p.getSaldoPendiente() : 0.0;
                    pendientes.merge(clienteId, pendiente, Double::sum);
                });

        List<Map<String, Object>> resultado = new ArrayList<>();
        nombres.forEach((clienteId, nombre) -> {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("clienteId", clienteId);
            fila.put("clienteNombre", nombre);
            fila.put("totalPendiente", redondear(pendientes.getOrDefault(clienteId, 0.0)));
            resultado.add(fila);
        });
        return resultado;
    }

    // ===== UTILIDADES =====
    private void validar(GastoDTO dto) {
        if (dto.getMonto() == null || dto.getMonto() < 0) {
            throw new RuntimeException("El monto debe ser mayor o igual a 0");
        }
        if (dto.getCategoria() == null || dto.getCategoria().isBlank()) {
            throw new RuntimeException("La categoría es obligatoria");
        }
        try {
            Gasto.Categoria.valueOf(dto.getCategoria());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Categoría no válida");
        }
        if (dto.getFormaPago() != null && !dto.getFormaPago().isBlank()) {
            try {
                Gasto.FormaPago.valueOf(dto.getFormaPago());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Forma de pago no válida");
            }
        }
        if (dto.getDescripcion() == null || dto.getDescripcion().isBlank()) {
            throw new RuntimeException("La descripción es obligatoria");
        }
        if (dto.getFecha() == null) {
            throw new RuntimeException("La fecha es obligatoria");
        }
    }

    private void aplicarDto(Gasto gasto, GastoDTO dto) {
        gasto.setCategoria(Gasto.Categoria.valueOf(dto.getCategoria()));
        gasto.setDescripcion(dto.getDescripcion());
        gasto.setMonto(dto.getMonto());
        gasto.setFecha(dto.getFecha());
        gasto.setProveedor(dto.getProveedor());
        gasto.setComprobante(dto.getComprobante());
        gasto.setFormaPago(dto.getFormaPago() != null && !dto.getFormaPago().isBlank()
                ? Gasto.FormaPago.valueOf(dto.getFormaPago()) : null);
        if (dto.getProyectoId() != null) {
            Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                    .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
            gasto.setProyecto(proyecto);
        } else {
            gasto.setProyecto(null);
        }
    }

    private Usuario resolverAgencia() {
        return usuarioRepository.findByRol(Usuario.Rol.ADMIN).stream().findFirst().orElse(usuarioActual());
    }

    private Gasto getGastoEntityById(Long id) {
        return gastoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado"));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private GastoDTO convertToDTO(Gasto g) {
        GastoDTO dto = new GastoDTO();
        dto.setId(g.getId());
        dto.setCategoria(g.getCategoria() != null ? g.getCategoria().name() : null);
        dto.setDescripcion(g.getDescripcion());
        dto.setMonto(g.getMonto());
        dto.setFecha(g.getFecha());
        dto.setProveedor(g.getProveedor());
        dto.setComprobante(g.getComprobante());
        dto.setFormaPago(g.getFormaPago() != null ? g.getFormaPago().name() : null);
        dto.setProyectoId(g.getProyecto() != null ? g.getProyecto().getId() : null);
        dto.setProyectoNombre(g.getProyecto() != null ? g.getProyecto().getNombre() : null);
        dto.setUsuarioId(g.getUsuario() != null ? g.getUsuario().getId() : null);
        dto.setUsuarioNombre(g.getUsuario() != null ? g.getUsuario().getNombre() : null);
        dto.setFechaCreacion(g.getFechaCreacion());
        return dto;
    }
}