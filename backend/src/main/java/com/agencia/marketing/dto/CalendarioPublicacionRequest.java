package com.agencia.marketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public class CalendarioPublicacionRequest {

    @NotNull(message = "El proyecto es obligatorio")
    private Long proyectoId;

    @NotBlank(message = "El canal es obligatorio")
    private String canal;

    @NotBlank(message = "El tipo de contenido es obligatorio")
    private String tipoContenido;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede superar 150 caracteres")
    private String titulo;

    private String descripcion;

    @NotNull(message = "La fecha de publicación es obligatoria")
    private LocalDate fechaPublicacion;

    @NotNull(message = "La hora de publicación es obligatoria")
    private LocalTime horaPublicacion;

    private Long asignadoAId;

    private Double valorEconomico;

    private String estado;

    public CalendarioPublicacionRequest() {}

    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal = canal; }
    public String getTipoContenido() { return tipoContenido; }
    public void setTipoContenido(String tipoContenido) { this.tipoContenido = tipoContenido; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public LocalTime getHoraPublicacion() { return horaPublicacion; }
    public void setHoraPublicacion(LocalTime horaPublicacion) { this.horaPublicacion = horaPublicacion; }
    public Long getAsignadoAId() { return asignadoAId; }
    public void setAsignadoAId(Long asignadoAId) { this.asignadoAId = asignadoAId; }
    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}