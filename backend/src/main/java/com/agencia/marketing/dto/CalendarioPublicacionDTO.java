package com.agencia.marketing.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CalendarioPublicacionDTO {

    private Long id;
    private Long proyectoId;
    private String proyectoNombre;
    private String canal;
    private String tipoContenido;
    private String titulo;
    private String descripcion;
    private LocalDate fechaPublicacion;
    private LocalTime horaPublicacion;
    private String estado;
    private Long asignadoAId;
    private String asignadoANombre;
    private Double valorEconomico;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaPublicacionReal;
    private int totalPiezas;
    private boolean tieneRevisionAprobada;

    public CalendarioPublicacionDTO() {}

    public CalendarioPublicacionDTO(Long id, Long proyectoId, String proyectoNombre, String canal,
                                    String tipoContenido, String titulo, String descripcion,
                                    LocalDate fechaPublicacion, LocalTime horaPublicacion, String estado,
                                    Long asignadoAId, String asignadoANombre, Double valorEconomico,
                                    LocalDateTime fechaCreacion, LocalDateTime fechaPublicacionReal,
                                    int totalPiezas, boolean tieneRevisionAprobada) {
        this.id = id;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.canal = canal;
        this.tipoContenido = tipoContenido;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaPublicacion = fechaPublicacion;
        this.horaPublicacion = horaPublicacion;
        this.estado = estado;
        this.asignadoAId = asignadoAId;
        this.asignadoANombre = asignadoANombre;
        this.valorEconomico = valorEconomico;
        this.fechaCreacion = fechaCreacion;
        this.fechaPublicacionReal = fechaPublicacionReal;
        this.totalPiezas = totalPiezas;
        this.tieneRevisionAprobada = tieneRevisionAprobada;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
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
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Long getAsignadoAId() { return asignadoAId; }
    public void setAsignadoAId(Long asignadoAId) { this.asignadoAId = asignadoAId; }
    public String getAsignadoANombre() { return asignadoANombre; }
    public void setAsignadoANombre(String asignadoANombre) { this.asignadoANombre = asignadoANombre; }
    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaPublicacionReal() { return fechaPublicacionReal; }
    public void setFechaPublicacionReal(LocalDateTime fechaPublicacionReal) { this.fechaPublicacionReal = fechaPublicacionReal; }
    public int getTotalPiezas() { return totalPiezas; }
    public void setTotalPiezas(int totalPiezas) { this.totalPiezas = totalPiezas; }
    public boolean isTieneRevisionAprobada() { return tieneRevisionAprobada; }
    public void setTieneRevisionAprobada(boolean tieneRevisionAprobada) { this.tieneRevisionAprobada = tieneRevisionAprobada; }
}