package com.agencia.marketing.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PortalPagoDTO {
    private Long id;
    private String concepto;
    private Double montoTotal;
    private Double montoPagado;
    private Double saldoPendiente;
    private String estado;
    private Long proyectoId;
    private String proyectoNombre;
    private LocalDateTime fechaCreacion;
    private LocalDate fechaUltimoAbono;

    public PortalPagoDTO() {}

    public PortalPagoDTO(Long id, String concepto, Double montoTotal, Double montoPagado, Double saldoPendiente,
                         String estado, Long proyectoId, String proyectoNombre, LocalDateTime fechaCreacion,
                         LocalDate fechaUltimoAbono) {
        this.id = id;
        this.concepto = concepto;
        this.montoTotal = montoTotal;
        this.montoPagado = montoPagado;
        this.saldoPendiente = saldoPendiente;
        this.estado = estado;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.fechaCreacion = fechaCreacion;
        this.fechaUltimoAbono = fechaUltimoAbono;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public Double getMontoTotal() { return montoTotal; }
    public void setMontoTotal(Double montoTotal) { this.montoTotal = montoTotal; }
    public Double getMontoPagado() { return montoPagado; }
    public void setMontoPagado(Double montoPagado) { this.montoPagado = montoPagado; }
    public Double getSaldoPendiente() { return saldoPendiente; }
    public void setSaldoPendiente(Double saldoPendiente) { this.saldoPendiente = saldoPendiente; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDate getFechaUltimoAbono() { return fechaUltimoAbono; }
    public void setFechaUltimoAbono(LocalDate fechaUltimoAbono) { this.fechaUltimoAbono = fechaUltimoAbono; }
}