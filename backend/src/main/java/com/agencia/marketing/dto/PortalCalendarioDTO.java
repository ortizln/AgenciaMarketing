package com.agencia.marketing.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class PortalCalendarioDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String canal;
    private String tipoContenido;
    private LocalDate fechaPublicacion;
    private LocalTime horaPublicacion;
    private String estado;
    private Long proyectoId;
    private String proyectoNombre;

    public PortalCalendarioDTO() {}

    public PortalCalendarioDTO(Long id, String titulo, String descripcion, String canal, String tipoContenido,
                               LocalDate fechaPublicacion, LocalTime horaPublicacion, String estado,
                               Long proyectoId, String proyectoNombre) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.canal = canal;
        this.tipoContenido = tipoContenido;
        this.fechaPublicacion = fechaPublicacion;
        this.horaPublicacion = horaPublicacion;
        this.estado = estado;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal = canal; }
    public String getTipoContenido() { return tipoContenido; }
    public void setTipoContenido(String tipoContenido) { this.tipoContenido = tipoContenido; }
    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public LocalTime getHoraPublicacion() { return horaPublicacion; }
    public void setHoraPublicacion(LocalTime horaPublicacion) { this.horaPublicacion = horaPublicacion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
}