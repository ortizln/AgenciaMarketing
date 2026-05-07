package com.agencia.marketing.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tareas")
public class Tarea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Column(name = "fecha_limite", nullable = false)
    private LocalDate fechaLimite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "valor_economico")
    private Double valorEconomico = 0.0;

    @ManyToOne
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyecto proyecto;

    @ManyToOne
    @JoinColumn(name = "asignado_a", nullable = false)
    private Usuario asignadoA;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @OneToMany(mappedBy = "tarea", cascade = CascadeType.ALL)
    private List<Entregable> entregables;

    @OneToMany(mappedBy = "tarea", cascade = CascadeType.ALL)
    private List<Comunicacion> comunicaciones;

    @Column(name = "cumplida")
    private Boolean cumplida = false;

    @Column(name = "fecha_cumplimiento")
    private LocalDate fechaCumplimiento;

    public enum Estado { PENDIENTE, EN_PROCESO, ENTREGADO, APROBADO }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }
    public Proyecto getProyecto() { return proyecto; }
    public void setProyecto(Proyecto proyecto) { this.proyecto = proyecto; }
    public Usuario getAsignadoA() { return asignadoA; }
    public void setAsignadoA(Usuario asignadoA) { this.asignadoA = asignadoA; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public List<Entregable> getEntregables() { return entregables; }
    public void setEntregables(List<Entregable> entregables) { this.entregables = entregables; }
    public List<Comunicacion> getComunicaciones() { return comunicaciones; }
    public void setComunicaciones(List<Comunicacion> comunicaciones) { this.comunicaciones = comunicaciones; }
    public Boolean getCumplida() { return cumplida; }
    public void setCumplida(Boolean cumplida) { this.cumplida = cumplida; }
    public LocalDate getFechaCumplimiento() { return fechaCumplimiento; }
    public void setFechaCumplimiento(LocalDate fechaCumplimiento) { this.fechaCumplimiento = fechaCumplimiento; }
}
