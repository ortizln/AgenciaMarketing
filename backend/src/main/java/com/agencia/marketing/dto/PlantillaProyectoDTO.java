package com.agencia.marketing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlantillaProyectoDTO {
    private Long id;

    @NotBlank(message = "El nombre de la plantilla es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    private String nombre;

    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String descripcion;

    private Boolean activo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Valid
    private List<PlantillaTareaDTO> tareas = new ArrayList<>();

    public PlantillaProyectoDTO() {}

    public PlantillaProyectoDTO(Long id, String nombre, String descripcion, Boolean activo,
                                LocalDateTime createdAt, LocalDateTime updatedAt,
                                List<PlantillaTareaDTO> tareas) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.tareas = tareas != null ? tareas : new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<PlantillaTareaDTO> getTareas() { return tareas; }
    public void setTareas(List<PlantillaTareaDTO> tareas) { this.tareas = tareas != null ? tareas : new ArrayList<>(); }
}