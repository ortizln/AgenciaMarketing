package com.agencia.marketing.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entregables")
public class Entregable {

    public enum Estado {
        BORRADOR, EN_REVISION, CAMBIOS_SOLICITADOS, APROBADO, RECHAZADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tarea_id", nullable = false)
    private Tarea tarea;

    @Column(name = "archivo_url", nullable = false)
    private String archivoUrl;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    private Integer version = 1;

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.BORRADOR;

    @ManyToOne
    @JoinColumn(name = "subido_por")
    private Usuario subidoPor;

    private String comentario;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "entregable", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("version ASC")
    private List<EntregableVersion> versiones = new ArrayList<>();

    @OneToMany(mappedBy = "entregable", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha DESC")
    private List<RevisionEntregable> revisiones = new ArrayList<>();

    public void addVersion(EntregableVersion version) {
        version.setEntregable(this);
        this.versiones.add(version);
    }

    public void addRevision(RevisionEntregable revision) {
        revision.setEntregable(this);
        this.revisiones.add(revision);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Tarea getTarea() { return tarea; }
    public void setTarea(Tarea tarea) { this.tarea = tarea; }
    public String getArchivoUrl() { return archivoUrl; }
    public void setArchivoUrl(String archivoUrl) { this.archivoUrl = archivoUrl; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Usuario getSubidoPor() { return subidoPor; }
    public void setSubidoPor(Usuario subidoPor) { this.subidoPor = subidoPor; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<EntregableVersion> getVersiones() { return versiones; }
    public void setVersiones(List<EntregableVersion> versiones) { this.versiones = versiones; }
    public List<RevisionEntregable> getRevisiones() { return revisiones; }
    public void setRevisiones(List<RevisionEntregable> revisiones) { this.revisiones = revisiones; }
}