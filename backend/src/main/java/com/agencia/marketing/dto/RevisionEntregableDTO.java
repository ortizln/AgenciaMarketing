package com.agencia.marketing.dto;

import com.agencia.marketing.entity.RevisionEntregable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class RevisionEntregableDTO {

    private Long id;
    private Integer version;
    private String accion;

    @NotNull(message = "La acción de revisión es obligatoria")
    private RevisionEntregable.Accion accionEnum;

    @Size(max = 500, message = "El comentario no puede superar 500 caracteres")
    private String comentario;

    private String usuarioNombre;
    private LocalDateTime fecha;

    public RevisionEntregableDTO() {}

    public RevisionEntregableDTO(Long id, Integer version, String accion, String comentario,
                                 String usuarioNombre, LocalDateTime fecha) {
        this.id = id;
        this.version = version;
        this.accion = accion;
        this.comentario = comentario;
        this.usuarioNombre = usuarioNombre;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public RevisionEntregable.Accion getAccionEnum() { return accionEnum; }
    public void setAccionEnum(RevisionEntregable.Accion accionEnum) { this.accionEnum = accionEnum; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}