package com.agencia.marketing.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "proyecto_servicios")
public class ProyectoServicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyecto proyecto;

    @ManyToOne
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(name = "precio_acordado", nullable = false)
    private Double precioAcordado;

    @Column(name = "costo_estimado")
    private Double costoEstimado;

    @Column(name = "horas_estimadas")
    private Double horasEstimadas;

    private String observaciones;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Proyecto getProyecto() { return proyecto; }
    public void setProyecto(Proyecto proyecto) { this.proyecto = proyecto; }

    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }

    public Double getPrecioAcordado() { return precioAcordado; }
    public void setPrecioAcordado(Double precioAcordado) { this.precioAcordado = precioAcordado; }

    public Double getCostoEstimado() { return costoEstimado; }
    public void setCostoEstimado(Double costoEstimado) { this.costoEstimado = costoEstimado; }

    public Double getHorasEstimadas() { return horasEstimadas; }
    public void setHorasEstimadas(Double horasEstimadas) { this.horasEstimadas = horasEstimadas; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}