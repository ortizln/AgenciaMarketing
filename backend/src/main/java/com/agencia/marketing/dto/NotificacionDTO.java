package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Notificacion;

import java.time.LocalDateTime;

public class NotificacionDTO {

    private Long id;

    private Long usuarioId;

    private Notificacion.Tipo tipo;

    private String titulo;

    private String mensaje;

    private String referencia;

    private Boolean leida;

    private LocalDateTime fecha;

    public NotificacionDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Notificacion.Tipo getTipo() { return tipo; }
    public void setTipo(Notificacion.Tipo tipo) { this.tipo = tipo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public Boolean getLeida() { return leida; }
    public void setLeida(Boolean leida) { this.leida = leida; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}