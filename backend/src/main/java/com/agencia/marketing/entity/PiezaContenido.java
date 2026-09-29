package com.agencia.marketing.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "piezas_contenido")
public class PiezaContenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "publicacion_id", nullable = false)
    private CalendarioPublicacion publicacion;

    @Column(length = 255)
    private String archivo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    private Integer version = 1;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "creador_id")
    private Usuario creador;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CalendarioPublicacion getPublicacion() { return publicacion; }
    public void setPublicacion(CalendarioPublicacion publicacion) { this.publicacion = publicacion; }
    public String getArchivo() { return archivo; }
    public void setArchivo(String archivo) { this.archivo = archivo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public Usuario getCreador() { return creador; }
    public void setCreador(Usuario creador) { this.creador = creador; }
}