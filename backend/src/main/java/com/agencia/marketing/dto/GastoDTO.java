package com.agencia.marketing.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class GastoDTO {
    private Long id;
    private String categoria;
    private String descripcion;
    private Double monto;
    private LocalDate fecha;
    private String proveedor;
    private String comprobante;
    private String formaPago;
    private Long proyectoId;
    private String proyectoNombre;
    private Long usuarioId;
    private String usuarioNombre;
    private LocalDateTime fechaCreacion;

    public GastoDTO() {}

    public GastoDTO(Long id, String categoria, String descripcion, Double monto, LocalDate fecha,
                    String proveedor, String comprobante, String formaPago,
                    Long proyectoId, String proyectoNombre,
                    Long usuarioId, String usuarioNombre, LocalDateTime fechaCreacion) {
        this.id = id;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fecha = fecha;
        this.proveedor = proveedor;
        this.comprobante = comprobante;
        this.formaPago = formaPago;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.usuarioId = usuarioId;
        this.usuarioNombre = usuarioNombre;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public String getComprobante() { return comprobante; }
    public void setComprobante(String comprobante) { this.comprobante = comprobante; }
    public String getFormaPago() { return formaPago; }
    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}