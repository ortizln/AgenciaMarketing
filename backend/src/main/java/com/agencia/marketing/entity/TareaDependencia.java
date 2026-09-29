package com.agencia.marketing.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tarea_dependencias",
        uniqueConstraints = @UniqueConstraint(columnNames = {"tarea_id", "tarea_dependiente_id"}))
public class TareaDependencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tarea_id", nullable = false)
    private Tarea tarea;

    @ManyToOne
    @JoinColumn(name = "tarea_dependiente_id", nullable = false)
    private Tarea tareaDependiente;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Tarea getTarea() { return tarea; }
    public void setTarea(Tarea tarea) { this.tarea = tarea; }
    public Tarea getTareaDependiente() { return tareaDependiente; }
    public void setTareaDependiente(Tarea tareaDependiente) { this.tareaDependiente = tareaDependiente; }
}