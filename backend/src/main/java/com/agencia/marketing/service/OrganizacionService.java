package com.agencia.marketing.service;

import com.agencia.marketing.dto.OrganizacionDTO;
import com.agencia.marketing.dto.OrganizacionRequest;
import com.agencia.marketing.dto.OrganizacionResumenDTO;
import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Organizacion;
import com.agencia.marketing.entity.Pago;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.ClienteRepository;
import com.agencia.marketing.repository.GastoRepository;
import com.agencia.marketing.repository.OrganizacionRepository;
import com.agencia.marketing.repository.PagoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizacionService {

    @Autowired
    private OrganizacionRepository organizacionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private GastoRepository gastoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    // ===== Usuario autenticado (mismo patrón existente en el resto de services) =====
    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    // ===== Resolución de la organización activa =====
    public Organizacion obtenerOrganizacionActiva() {
        Usuario usuario = usuarioActual();
        if (usuario == null || usuario.getOrganizacion() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Necesita organización configurada. Asigne una organización a su usuario.");
        }
        return usuario.getOrganizacion();
    }

    public Long obtenerOrganizacionIdActiva() {
        Usuario usuario = usuarioActual();
        if (usuario == null || usuario.getOrganizacion() == null) {
            throw new IllegalStateException("Necesita organización configurada");
        }
        return usuario.getOrganizacion().getId();
    }

    public Long obtenerOrganizacionIdSiExiste() {
        Usuario usuario = usuarioActual();
        return usuario != null && usuario.getOrganizacion() != null
                ? usuario.getOrganizacion().getId() : null;
    }

    public Organizacion obtenerOrganizacionParaAsignacion() {
        Long organizacionId = obtenerOrganizacionIdSiExiste();
        if (organizacionId == null) {
            return null;
        }
        return organizacionRepository.findById(organizacionId).orElse(null);
    }

    // ===== Regla de acceso entre organizaciones =====
    // usuario sin organización (o contexto de sistema sin auth) => bypass administrador global
    public void validarAcceso(Long organizacionIdEntidad) {
        Usuario usuario = usuarioActual();
        if (usuario == null || usuario.getOrganizacion() == null) {
            return;
        }
        Long organizacionIdUsuario = usuario.getOrganizacion().getId();
        if (organizacionIdEntidad == null || !organizacionIdEntidad.equals(organizacionIdUsuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tiene acceso a datos de otra organización");
        }
    }

    public void validarAcceso(Cliente entidad) {
        validarAcceso(entidad != null && entidad.getOrganizacion() != null
                ? entidad.getOrganizacion().getId() : null);
    }

    public void validarAcceso(Proyecto entidad) {
        validarAcceso(entidad != null && entidad.getOrganizacion() != null
                ? entidad.getOrganizacion().getId() : null);
    }

    public void validarAcceso(Usuario entidad) {
        validarAcceso(entidad != null && entidad.getOrganizacion() != null
                ? entidad.getOrganizacion().getId() : null);
    }

    // ===== Administración (solo ADMIN global) =====
    public List<OrganizacionDTO> listar() {
        return organizacionRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public OrganizacionDTO obtener(Long id) {
        Organizacion org = organizacionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organización no encontrada"));
        return toDTO(org);
    }

    @Transactional
    public OrganizacionDTO crear(OrganizacionRequest request) {
        Organizacion org = new Organizacion();
        org.setNombre(request.getNombre());
        org.setNombreComercial(request.getNombreComercial());
        org.setRuc(request.getRuc());
        org.setDireccion(request.getDireccion());
        org.setTelefono(request.getTelefono());
        org.setEmail(request.getEmail());
        org.setPlan(request.getPlan() != null ? request.getPlan() : Organizacion.Plan.STARTER);
        org.setActivo(true);
        org = organizacionRepository.save(org);
        auditoriaService.registrar("CREAR", "ORGANIZACION", org.getId(), "Organización: " + org.getNombre());
        return toDTO(org);
    }

    @Transactional
    public OrganizacionDTO actualizar(Long id, OrganizacionRequest request) {
        Organizacion org = organizacionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organización no encontrada"));
        org.setNombre(request.getNombre());
        org.setNombreComercial(request.getNombreComercial());
        org.setRuc(request.getRuc());
        org.setDireccion(request.getDireccion());
        org.setTelefono(request.getTelefono());
        org.setEmail(request.getEmail());
        if (request.getPlan() != null) {
            org.setPlan(request.getPlan());
        }
        org = organizacionRepository.save(org);
        auditoriaService.registrar("ACTUALIZAR", "ORGANIZACION", org.getId(), "Organización: " + org.getNombre());
        return toDTO(org);
    }

    @Transactional
    public void desactivar(Long id) {
        Organizacion org = organizacionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organización no encontrada"));
        org.setActivo(false);
        organizacionRepository.save(org);
        auditoriaService.registrar("INACTIVAR", "ORGANIZACION", id, "Organización: " + org.getNombre());
    }

    // ===== Resúmenes / KPIs =====
    public OrganizacionResumenDTO resumen(Long organizacionId) {
        Organizacion org = organizacionRepository.findById(organizacionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organización no encontrada"));

        long totalClientes = clienteRepository.countByOrganizacionId(organizacionId);
        long totalProyectos = proyectoRepository.countByOrganizacionId(organizacionId);
        long totalUsuarios = usuarioRepository.countByOrganizacionId(organizacionId);

        double totalFacturado = 0.0;
        double totalGastos = 0.0;
        for (Proyecto proyecto : proyectoRepository.findByOrganizacionIdOrderByFechaInicioDesc(organizacionId)) {
            for (Pago pago : pagoRepository.findByProyectoId(proyecto.getId())) {
                if (pago.getTipoMovimiento() == Pago.TipoMovimiento.COBRO_CLIENTE
                        && pago.getMontoPagado() != null) {
                    totalFacturado += pago.getMontoPagado();
                }
            }
            Double gastos = gastoRepository.totalPorProyecto(proyecto.getId());
            if (gastos != null) {
                totalGastos += gastos;
            }
        }

        totalFacturado = redondear(totalFacturado);
        totalGastos = redondear(totalGastos);
        double utilidad = redondear(totalFacturado - totalGastos);

        return new OrganizacionResumenDTO(org.getId(), org.getNombre(), totalClientes,
                totalProyectos, totalUsuarios, totalFacturado, totalGastos, utilidad);
    }

    public OrganizacionResumenDTO resumenDeMiOrganizacion() {
        return resumen(obtenerOrganizacionIdActiva());
    }

    // ===== Conversión =====
    private OrganizacionDTO toDTO(Organizacion org) {
        return new OrganizacionDTO(
                org.getId(), org.getNombre(), org.getNombreComercial(), org.getRuc(), org.getDireccion(),
                org.getTelefono(), org.getEmail(), org.getPlan(), org.getActivo(), org.getFechaCreacion(),
                proyectoRepository.countByOrganizacionId(org.getId()),
                clienteRepository.countByOrganizacionId(org.getId()),
                usuarioRepository.countByOrganizacionId(org.getId())
        );
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}