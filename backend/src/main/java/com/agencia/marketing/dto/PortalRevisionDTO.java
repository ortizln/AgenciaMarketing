package com.agencia.marketing.dto;

import java.time.LocalDateTime;

public class PortalRevisionDTO {
    private Long entregableId;
    private String entregableNombre;
    private Integer version;
    private String estado;
    private LocalDateTime fechaEntrega;
    private Long proyectoId;
    private String proyectoNombre;
    private String tareaNombre;
    private String ultimaRevisionAccion;
    private String ultimaRevisionComentario;
    private String ultimaRevisionUsuario;
    private LocalDateTime ultimaRevisionFecha;
    private Boolean puedeAprobar;

    public PortalRevisionDTO() {}

    public PortalRevisionDTO(Long entregableId, String entregableNombre, Integer version, String estado,
                             LocalDateTime fechaEntrega, Long proyectoId, String proyectoNombre, String tareaNombre,
                             String ultimaRevisionAccion, String ultimaRevisionComentario,
                             String ultimaRevisionUsuario, LocalDateTime ultimaRevisionFecha, Boolean puedeAprobar) {
        this.entregableId = entregableId;
        this.entregableNombre = entregableNombre;
        this.version = version;
        this.estado = estado;
        this.fechaEntrega = fechaEntrega;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.tareaNombre = tareaNombre;
        this.ultimaRevisionAccion = ultimaRevisionAccion;
        this.ultimaRevisionComentario = ultimaRevisionComentario;
        this.ultimaRevisionUsuario = ultimaRevisionUsuario;
        this.ultimaRevisionFecha = ultimaRevisionFecha;
        this.puedeAprobar = puedeAprobar;
    }

    public Long getEntregableId() { return entregableId; }
    public void setEntregableId(Long entregableId) { this.entregableId = entregableId; }
    public String getEntregableNombre() { return entregableNombre; }
    public void setEntregableNombre(String entregableNombre) { this.entregableNombre = entregableNombre; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
    public String getTareaNombre() { return tareaNombre; }
    public void setTareaNombre(String tareaNombre) { this.tareaNombre = tareaNombre; }
    public String getUltimaRevisionAccion() { return ultimaRevisionAccion; }
    public void setUltimaRevisionAccion(String ultimaRevisionAccion) { this.ultimaRevisionAccion = ultimaRevisionAccion; }
    public String getUltimaRevisionComentario() { return ultimaRevisionComentario; }
    public void setUltimaRevisionComentario(String ultimaRevisionComentario) { this.ultimaRevisionComentario = ultimaRevisionComentario; }
    public String getUltimaRevisionUsuario() { return ultimaRevisionUsuario; }
    public void setUltimaRevisionUsuario(String ultimaRevisionUsuario) { this.ultimaRevisionUsuario = ultimaRevisionUsuario; }
    public LocalDateTime getUltimaRevisionFecha() { return ultimaRevisionFecha; }
    public void setUltimaRevisionFecha(LocalDateTime ultimaRevisionFecha) { this.ultimaRevisionFecha = ultimaRevisionFecha; }
    public Boolean getPuedeAprobar() { return puedeAprobar; }
    public void setPuedeAprobar(Boolean puedeAprobar) { this.puedeAprobar = puedeAprobar; }
}