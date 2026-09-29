package com.agencia.marketing.dto;

import java.time.LocalDate;

public class PortalProyectoDTO {
    private Long id;
    private String nombre;
    private String estado;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer porcentajeAvance;
    private Double presupuesto;
    private long totalTareas;
    private long tareasCompletadas;
    private Double ingresoTotal;
    private Double costoTotal;
    private Double rentabilidad;

    public PortalProyectoDTO() {}

    public PortalProyectoDTO(Long id, String nombre, String estado, LocalDate fechaInicio, LocalDate fechaFin,
                             Integer porcentajeAvance, Double presupuesto, long totalTareas, long tareasCompletadas,
                             Double ingresoTotal, Double costoTotal, Double rentabilidad) {
        this.id = id;
        this.nombre = nombre;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.porcentajeAvance = porcentajeAvance;
        this.presupuesto = presupuesto;
        this.totalTareas = totalTareas;
        this.tareasCompletadas = tareasCompletadas;
        this.ingresoTotal = ingresoTotal;
        this.costoTotal = costoTotal;
        this.rentabilidad = rentabilidad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public Integer getPorcentajeAvance() { return porcentajeAvance; }
    public void setPorcentajeAvance(Integer porcentajeAvance) { this.porcentajeAvance = porcentajeAvance; }
    public Double getPresupuesto() { return presupuesto; }
    public void setPresupuesto(Double presupuesto) { this.presupuesto = presupuesto; }
    public long getTotalTareas() { return totalTareas; }
    public void setTotalTareas(long totalTareas) { this.totalTareas = totalTareas; }
    public long getTareasCompletadas() { return tareasCompletadas; }
    public void setTareasCompletadas(long tareasCompletadas) { this.tareasCompletadas = tareasCompletadas; }
    public Double getIngresoTotal() { return ingresoTotal; }
    public void setIngresoTotal(Double ingresoTotal) { this.ingresoTotal = ingresoTotal; }
    public Double getCostoTotal() { return costoTotal; }
    public void setCostoTotal(Double costoTotal) { this.costoTotal = costoTotal; }
    public Double getRentabilidad() { return rentabilidad; }
    public void setRentabilidad(Double rentabilidad) { this.rentabilidad = rentabilidad; }
}