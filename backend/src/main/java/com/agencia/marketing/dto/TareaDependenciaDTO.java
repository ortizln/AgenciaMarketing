package com.agencia.marketing.dto;

import jakarta.validation.constraints.NotNull;

public class TareaDependenciaDTO {

    private Long id;

    @NotNull(message = "La tarea es obligatoria")
    private Long tareaId;

    private String tareaNombre;

    @NotNull(message = "La tarea dependiente es obligatoria")
    private Long tareaDependienteId;

    private String tareaDependienteNombre;

    public TareaDependenciaDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTareaId() { return tareaId; }
    public void setTareaId(Long tareaId) { this.tareaId = tareaId; }
    public String getTareaNombre() { return tareaNombre; }
    public void setTareaNombre(String tareaNombre) { this.tareaNombre = tareaNombre; }
    public Long getTareaDependienteId() { return tareaDependienteId; }
    public void setTareaDependienteId(Long tareaDependienteId) { this.tareaDependienteId = tareaDependienteId; }
    public String getTareaDependienteNombre() { return tareaDependienteNombre; }
    public void setTareaDependienteNombre(String tareaDependienteNombre) { this.tareaDependienteNombre = tareaDependienteNombre; }
}