package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Comunicacion;

import java.time.LocalDateTime;

public class ComunicacionDTO {
    private Long id;
    private Comunicacion.Tipo tipo;
    private String contenido;
    private Long tareaId;
    private Long proyectoId;
    private Long usuarioId;
    private String usuarioNombre;
    private LocalDateTime fecha;

    public ComunicacionDTO() {}

    public ComunicacionDTO(Long id, Comunicacion.Tipo tipo, String contenido,
                           Long tareaId, Long proyectoId, Long usuarioId,
                           String usuarioNombre, LocalDateTime fecha) {
        this.id = id;
        this.tipo = tipo;
        this.contenido = contenido;
        this.tareaId = tareaId;
        this.proyectoId = proyectoId;
        this.usuarioId = usuarioId;
        this.usuarioNombre = usuarioNombre;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Comunicacion.Tipo getTipo() { return tipo; }
    public void setTipo(Comunicacion.Tipo tipo) { this.tipo = tipo; }

    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    public Long getTareaId() { return tareaId; }
    public void setTareaId(Long tareaId) { this.tareaId = tareaId; }

    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
