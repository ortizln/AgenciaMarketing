package com.agencia.marketing.dto;

import java.time.LocalDateTime;

public class PiezaContenidoDTO {

    private Long id;
    private Long publicacionId;
    private String archivo;
    private String descripcion;
    private Integer version;
    private LocalDateTime fechaCreacion;
    private String creadorNombre;

    public PiezaContenidoDTO() {}

    public PiezaContenidoDTO(Long id, Long publicacionId, String archivo, String descripcion,
                             Integer version, LocalDateTime fechaCreacion, String creadorNombre) {
        this.id = id;
        this.publicacionId = publicacionId;
        this.archivo = archivo;
        this.descripcion = descripcion;
        this.version = version;
        this.fechaCreacion = fechaCreacion;
        this.creadorNombre = creadorNombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPublicacionId() { return publicacionId; }
    public void setPublicacionId(Long publicacionId) { this.publicacionId = publicacionId; }
    public String getArchivo() { return archivo; }
    public void setArchivo(String archivo) { this.archivo = archivo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public String getCreadorNombre() { return creadorNombre; }
    public void setCreadorNombre(String creadorNombre) { this.creadorNombre = creadorNombre; }
}