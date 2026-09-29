package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Cotizacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CotizacionDTO {

    private Long id;
    private Long proyectoId;
    private String proyectoNombre;
    private Long clienteId;
    private String clienteNombre;
    private Long prospectoId;
    private String numero;
    private Double total;
    private Integer validezDias;
    private Cotizacion.Estado estado;
    private String notas;
    private Long creadoPorId;
    private String creadoPorNombre;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    private LocalDateTime fechaCreacion;
    private List<DetalleCotizacionDTO> items = new ArrayList<>();
    private String estadoDetalle;

    public CotizacionDTO() {
    }

    public CotizacionDTO(Long id, Long proyectoId, String proyectoNombre, Long clienteId, String clienteNombre,
                         Long prospectoId, String numero, Double total, Integer validezDias, Cotizacion.Estado estado,
                         String notas, Long creadoPorId, String creadoPorNombre, LocalDate fechaEmision,
                         LocalDate fechaVencimiento, LocalDateTime fechaCreacion, List<DetalleCotizacionDTO> items,
                         String estadoDetalle) {
        this.id = id;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.prospectoId = prospectoId;
        this.numero = numero;
        this.total = total;
        this.validezDias = validezDias;
        this.estado = estado;
        this.notas = notas;
        this.creadoPorId = creadoPorId;
        this.creadoPorNombre = creadoPorNombre;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.fechaCreacion = fechaCreacion;
        if (items != null) {
            this.items = items;
        }
        this.estadoDetalle = estadoDetalle;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProyectoId() {
        return proyectoId;
    }

    public void setProyectoId(Long proyectoId) {
        this.proyectoId = proyectoId;
    }

    public String getProyectoNombre() {
        return proyectoNombre;
    }

    public void setProyectoNombre(String proyectoNombre) {
        this.proyectoNombre = proyectoNombre;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public Long getProspectoId() {
        return prospectoId;
    }

    public void setProspectoId(Long prospectoId) {
        this.prospectoId = prospectoId;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public Integer getValidezDias() {
        return validezDias;
    }

    public void setValidezDias(Integer validezDias) {
        this.validezDias = validezDias;
    }

    public Cotizacion.Estado getEstado() {
        return estado;
    }

    public void setEstado(Cotizacion.Estado estado) {
        this.estado = estado;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Long getCreadoPorId() {
        return creadoPorId;
    }

    public void setCreadoPorId(Long creadoPorId) {
        this.creadoPorId = creadoPorId;
    }

    public String getCreadoPorNombre() {
        return creadoPorNombre;
    }

    public void setCreadoPorNombre(String creadoPorNombre) {
        this.creadoPorNombre = creadoPorNombre;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<DetalleCotizacionDTO> getItems() {
        return items;
    }

    public void setItems(List<DetalleCotizacionDTO> items) {
        this.items = items;
    }

    public String getEstadoDetalle() {
        return estadoDetalle;
    }

    public void setEstadoDetalle(String estadoDetalle) {
        this.estadoDetalle = estadoDetalle;
    }
}
