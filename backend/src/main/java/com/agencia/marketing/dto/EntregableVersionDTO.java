package com.agencia.marketing.dto;

import java.time.LocalDateTime;

public class EntregableVersionDTO {

    private Long id;
    private Integer version;
    private String archivoUrl;
    private String nombreArchivo;
    private String comentario;
    private String subidoPorNombre;
    private LocalDateTime fecha;

    public EntregableVersionDTO() {}

    public EntregableVersionDTO(Long id, Integer version, String archivoUrl, String nombreArchivo,
                                String comentario, String subidoPorNombre, LocalDateTime fecha) {
        this.id = id;
        this.version = version;
        this.archivoUrl = archivoUrl;
        this.nombreArchivo = nombreArchivo;
        this.comentario = comentario;
        this.subidoPorNombre = subidoPorNombre;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getArchivoUrl() { return archivoUrl; }
    public void setArchivoUrl(String archivoUrl) { this.archivoUrl = archivoUrl; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public String getSubidoPorNombre() { return subidoPorNombre; }
    public void setSubidoPorNombre(String subidoPorNombre) { this.subidoPorNombre = subidoPorNombre; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}