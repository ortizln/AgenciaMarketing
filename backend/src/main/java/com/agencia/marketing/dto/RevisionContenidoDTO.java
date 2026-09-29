package com.agencia.marketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class RevisionContenidoDTO {

    private Long id;

    @NotNull(message = "La pieza es obligatoria")
    private Long piezaId;

    private Long revisorId;
    private String revisorNombre;

    private String comentario;

    @NotBlank(message = "El estado de la revisión es obligatorio")
    private String estado;

    private LocalDateTime fecha;

    public RevisionContenidoDTO() {}

    public RevisionContenidoDTO(Long id, Long piezaId, Long revisorId, String revisorNombre,
                                String comentario, String estado, LocalDateTime fecha) {
        this.id = id;
        this.piezaId = piezaId;
        this.revisorId = revisorId;
        this.revisorNombre = revisorNombre;
        this.comentario = comentario;
        this.estado = estado;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPiezaId() { return piezaId; }
    public void setPiezaId(Long piezaId) { this.piezaId = piezaId; }
    public Long getRevisorId() { return revisorId; }
    public void setRevisorId(Long revisorId) { this.revisorId = revisorId; }
    public String getRevisorNombre() { return revisorNombre; }
    public void setRevisorNombre(String revisorNombre) { this.revisorNombre = revisorNombre; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}