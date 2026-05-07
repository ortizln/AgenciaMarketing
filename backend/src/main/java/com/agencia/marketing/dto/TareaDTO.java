package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Tarea;

import java.time.LocalDate;

public class TareaDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaLimite;
    private Tarea.Estado estado;
    private Double valorEconomico;
    private Long proyectoId;
    private String proyectoNombre;
    private Long asignadoAId;
    private String asignadoANombre;
    private Boolean cumplida;
    private LocalDate fechaCumplimiento;

    public TareaDTO() {}

    public TareaDTO(Long id, String nombre, String descripcion, LocalDate fechaLimite,
                    Tarea.Estado estado, Double valorEconomico, Long proyectoId,
                    String proyectoNombre, Long asignadoAId, String asignadoANombre) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaLimite = fechaLimite;
        this.estado = estado;
        this.valorEconomico = valorEconomico;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.asignadoAId = asignadoAId;
        this.asignadoANombre = asignadoANombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }

    public Tarea.Estado getEstado() { return estado; }
    public void setEstado(Tarea.Estado estado) { this.estado = estado; }

    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }

    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }

    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }

    public Long getAsignadoAId() { return asignadoAId; }
    public void setAsignadoAId(Long asignadoAId) { this.asignadoAId = asignadoAId; }
    public String getAsignadoANombre() { return asignadoANombre; }
    public void setAsignadoANombre(String asignadoANombre) { this.asignadoANombre = asignadoANombre; }
    public Boolean getCumplida() { return cumplida; }
    public void setCumplida(Boolean cumplida) { this.cumplida = cumplida; }
    public LocalDate getFechaCumplimiento() { return fechaCumplimiento; }
    public void setFechaCumplimiento(LocalDate fechaCumplimiento) { this.fechaCumplimiento = fechaCumplimiento; }
}
