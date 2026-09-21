package com.agencia.marketing.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "plantilla_tareas")
public class PlantillaTarea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "plantilla_id", nullable = false)
    private PlantillaProyecto plantilla;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(name = "dias_duracion", nullable = false)
    private Integer diasDuracion = 0;

    @Column(name = "valor_economico")
    private Double valorEconomico = 0.0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PlantillaProyecto getPlantilla() { return plantilla; }
    public void setPlantilla(PlantillaProyecto plantilla) { this.plantilla = plantilla; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }

    public Integer getDiasDuracion() { return diasDuracion; }
    public void setDiasDuracion(Integer diasDuracion) { this.diasDuracion = diasDuracion; }

    public Double getValorEconomico() { return valorEconomico; }
    public void setValorEconomico(Double valorEconomico) { this.valorEconomico = valorEconomico; }
}