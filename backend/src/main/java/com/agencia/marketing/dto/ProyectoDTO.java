package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Proyecto;

import java.time.LocalDate;

public class ProyectoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Proyecto.Estado estado;
    private Integer porcentajeAvance;
    private Double valorProyecto;
    private Long clienteId;
    private String clienteNombre;
    private Long managerId;
    private String managerNombre;

    public ProyectoDTO() {}

    public ProyectoDTO(Long id, String nombre, String descripcion, LocalDate fechaInicio,
                       LocalDate fechaFin, Proyecto.Estado estado, Integer porcentajeAvance,
                       Long clienteId, String clienteNombre, Long managerId, String managerNombre) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
        this.porcentajeAvance = porcentajeAvance;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.managerId = managerId;
        this.managerNombre = managerNombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public Proyecto.Estado getEstado() { return estado; }
    public void setEstado(Proyecto.Estado estado) { this.estado = estado; }

    public Integer getPorcentajeAvance() { return porcentajeAvance; }
    public void setPorcentajeAvance(Integer porcentajeAvance) { this.porcentajeAvance = porcentajeAvance; }
    public Double getValorProyecto() { return valorProyecto; }
    public void setValorProyecto(Double valorProyecto) { this.valorProyecto = valorProyecto; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public Long getManagerId() { return managerId; }
    public void setManagerId(Long managerId) { this.managerId = managerId; }

    public String getManagerNombre() { return managerNombre; }
    public void setManagerNombre(String managerNombre) { this.managerNombre = managerNombre; }
}
