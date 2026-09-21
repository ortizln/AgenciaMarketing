package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Entregable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class EntregableDTO {

    private Long id;

    @NotNull(message = "La tarea es obligatoria")
    private Long tareaId;

    private String tareaNombre;

    private String archivoUrl;

    @NotBlank(message = "El nombre del archivo es obligatorio")
    @Size(max = 255, message = "El nombre no puede superar 255 caracteres")
    private String nombreArchivo;

    private Integer version;

    private Entregable.Estado estado;

    @Size(max = 500, message = "El comentario no puede superar 500 caracteres")
    private String comentario;

    private String subidoPorNombre;
    private LocalDateTime fechaEntrega;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<EntregableVersionDTO> versiones;
    private List<RevisionEntregableDTO> revisiones;

    public EntregableDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTareaId() { return tareaId; }
    public void setTareaId(Long tareaId) { this.tareaId = tareaId; }
    public String getTareaNombre() { return tareaNombre; }
    public void setTareaNombre(String tareaNombre) { this.tareaNombre = tareaNombre; }
    public String getArchivoUrl() { return archivoUrl; }
    public void setArchivoUrl(String archivoUrl) { this.archivoUrl = archivoUrl; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Entregable.Estado getEstado() { return estado; }
    public void setEstado(Entregable.Estado estado) { this.estado = estado; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public String getSubidoPorNombre() { return subidoPorNombre; }
    public void setSubidoPorNombre(String subidoPorNombre) { this.subidoPorNombre = subidoPorNombre; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<EntregableVersionDTO> getVersiones() { return versiones; }
    public void setVersiones(List<EntregableVersionDTO> versiones) { this.versiones = versiones; }
    public List<RevisionEntregableDTO> getRevisiones() { return revisiones; }
    public void setRevisiones(List<RevisionEntregableDTO> revisiones) { this.revisiones = revisiones; }
}