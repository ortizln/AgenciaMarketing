package com.agencia.marketing.dto;

import java.time.LocalDateTime;

public class PortalEntregableDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private Integer version;
    private String estado;
    private LocalDateTime fechaSubida;
    private Long proyectoId;
    private String proyectoNombre;
    private Long tareaId;
    private String tareaNombre;
    private String subidoPorNombre;
    private String urlDescarga;

    public PortalEntregableDTO() {}

    public PortalEntregableDTO(Long id, String nombre, String descripcion, Integer version, String estado,
                               LocalDateTime fechaSubida, Long proyectoId, String proyectoNombre,
                               Long tareaId, String tareaNombre, String subidoPorNombre, String urlDescarga) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.version = version;
        this.estado = estado;
        this.fechaSubida = fechaSubida;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.tareaId = tareaId;
        this.tareaNombre = tareaNombre;
        this.subidoPorNombre = subidoPorNombre;
        this.urlDescarga = urlDescarga;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaSubida() { return fechaSubida; }
    public void setFechaSubida(LocalDateTime fechaSubida) { this.fechaSubida = fechaSubida; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
    public Long getTareaId() { return tareaId; }
    public void setTareaId(Long tareaId) { this.tareaId = tareaId; }
    public String getTareaNombre() { return tareaNombre; }
    public void setTareaNombre(String tareaNombre) { this.tareaNombre = tareaNombre; }
    public String getSubidoPorNombre() { return subidoPorNombre; }
    public void setSubidoPorNombre(String subidoPorNombre) { this.subidoPorNombre = subidoPorNombre; }
    public String getUrlDescarga() { return urlDescarga; }
    public void setUrlDescarga(String urlDescarga) { this.urlDescarga = urlDescarga; }
}