package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Proyecto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ProyectoDTO {
    private Long id;

    @NotBlank(message = "El nombre del proyecto es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    private String nombre;

    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String descripcion;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    private Proyecto.Estado estado;

    @Min(value = 0, message = "El porcentaje de avance no puede ser negativo")
    private Integer porcentajeAvance;

    @DecimalMin(value = "0.0", inclusive = false, message = "El valor del proyecto debe ser mayor que 0")
    private Double valorProyecto;

    @NotNull(message = "El cliente es obligatorio")
    private Long clienteId;

    private String clienteNombre;

    @NotNull(message = "El manager es obligatorio")
    private Long managerId;

    private String managerNombre;

    private Long plantillaId;

    private Integer numServicios;

    private Double totalAcordado;

    private Double totalCosto;

    private Double totalHoras;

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

    public ProyectoDTO(Long id, String nombre, String descripcion, LocalDate fechaInicio,
                       LocalDate fechaFin, Proyecto.Estado estado, Integer porcentajeAvance,
                       Long clienteId, String clienteNombre, Long managerId, String managerNombre,
                       Integer numServicios, Double totalAcordado, Double totalCosto, Double totalHoras) {
        this(id, nombre, descripcion, fechaInicio, fechaFin, estado, porcentajeAvance,
                clienteId, clienteNombre, managerId, managerNombre);
        this.numServicios = numServicios;
        this.totalAcordado = totalAcordado;
        this.totalCosto = totalCosto;
        this.totalHoras = totalHoras;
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

    public Long getPlantillaId() { return plantillaId; }
    public void setPlantillaId(Long plantillaId) { this.plantillaId = plantillaId; }

    public Integer getNumServicios() { return numServicios; }
    public void setNumServicios(Integer numServicios) { this.numServicios = numServicios; }

    public Double getTotalAcordado() { return totalAcordado; }
    public void setTotalAcordado(Double totalAcordado) { this.totalAcordado = totalAcordado; }

    public Double getTotalCosto() { return totalCosto; }
    public void setTotalCosto(Double totalCosto) { this.totalCosto = totalCosto; }

    public Double getTotalHoras() { return totalHoras; }
    public void setTotalHoras(Double totalHoras) { this.totalHoras = totalHoras; }
}
