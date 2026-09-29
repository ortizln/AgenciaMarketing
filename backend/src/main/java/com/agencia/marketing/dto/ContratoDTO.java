package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Contrato;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ContratoDTO {

    private Long id;
    private Long proyectoId;
    private String proyectoNombre;
    private Long clienteId;
    private String clienteNombre;
    private Long cotizacionId;
    private String numero;
    private Double monto;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Contrato.Estado estado;
    private String condiciones;
    private Long firmadoPorId;
    private String firmadoPorNombre;
    private LocalDate fechaFirma;
    private LocalDateTime fechaCreacion;

    public ContratoDTO() {
    }

    public ContratoDTO(Long id, Long proyectoId, String proyectoNombre, Long clienteId, String clienteNombre,
                       Long cotizacionId, String numero, Double monto, LocalDate fechaInicio, LocalDate fechaFin,
                       Contrato.Estado estado, String condiciones, Long firmadoPorId, String firmadoPorNombre,
                       LocalDate fechaFirma, LocalDateTime fechaCreacion) {
        this.id = id;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.cotizacionId = cotizacionId;
        this.numero = numero;
        this.monto = monto;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
        this.condiciones = condiciones;
        this.firmadoPorId = firmadoPorId;
        this.firmadoPorNombre = firmadoPorNombre;
        this.fechaFirma = fechaFirma;
        this.fechaCreacion = fechaCreacion;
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

    public Long getCotizacionId() {
        return cotizacionId;
    }

    public void setCotizacionId(Long cotizacionId) {
        this.cotizacionId = cotizacionId;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Contrato.Estado getEstado() {
        return estado;
    }

    public void setEstado(Contrato.Estado estado) {
        this.estado = estado;
    }

    public String getCondiciones() {
        return condiciones;
    }

    public void setCondiciones(String condiciones) {
        this.condiciones = condiciones;
    }

    public Long getFirmadoPorId() {
        return firmadoPorId;
    }

    public void setFirmadoPorId(Long firmadoPorId) {
        this.firmadoPorId = firmadoPorId;
    }

    public String getFirmadoPorNombre() {
        return firmadoPorNombre;
    }

    public void setFirmadoPorNombre(String firmadoPorNombre) {
        this.firmadoPorNombre = firmadoPorNombre;
    }

    public LocalDate getFechaFirma() {
        return fechaFirma;
    }

    public void setFechaFirma(LocalDate fechaFirma) {
        this.fechaFirma = fechaFirma;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
