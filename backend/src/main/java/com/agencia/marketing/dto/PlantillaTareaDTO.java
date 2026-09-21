package com.agencia.marketing.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PlantillaTareaDTO {
    private Long id;

    @NotBlank(message = "El nombre de la tarea es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    private String nombre;

    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String descripcion;

    @Min(value = 0, message = "El orden no puede ser negativo")
    private Integer orden;

    @Min(value = 0, message = "La duración no puede ser negativa")
    private Integer diasDuracion;

    private Double valorEconomico;

    public PlantillaTareaDTO() {}

    public PlantillaTareaDTO(Long id, String nombre, String descripcion, Integer orden,
                             Integer diasDuracion, Double valorEconomico) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.orden = orden;
        this.diasDuracion = diasDuracion;
        this.valorEconomico = valorEconomico;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }

    public Integer getDiasDuracion() { return diasDuracion; }
    public void setDiasDuracion(Integer diasDuracion) { this.diasDuracion = diasDuracion; }

    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }
}