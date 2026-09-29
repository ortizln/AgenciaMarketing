package com.agencia.marketing.dto;

import com.agencia.marketing.entity.RegistroTiempo;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class RegistroTiempoDTO {

    private Long id;

    @NotNull(message = "La tarea es obligatoria")
    private Long tareaId;

    private String tareaNombre;

    private Long usuarioId;

    private String usuarioNombre;

    private LocalDateTime inicio;

    private LocalDateTime fin;

    private Integer minutos;

    private String descripcion;

    private RegistroTiempo.Estado estado;

    private boolean activo;

    public RegistroTiempoDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTareaId() { return tareaId; }
    public void setTareaId(Long tareaId) { this.tareaId = tareaId; }
    public String getTareaNombre() { return tareaNombre; }
    public void setTareaNombre(String tareaNombre) { this.tareaNombre = tareaNombre; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFin() { return fin; }
    public void setFin(LocalDateTime fin) { this.fin = fin; }
    public Integer getMinutos() { return minutos; }
    public void setMinutos(Integer minutos) { this.minutos = minutos; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public RegistroTiempo.Estado getEstado() { return estado; }
    public void setEstado(RegistroTiempo.Estado estado) { this.estado = estado; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}