package com.agencia.marketing.dto;

import com.agencia.marketing.entity.ProyectoServicio;
import com.agencia.marketing.entity.Servicio;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PositiveOrZero;

public class ProyectoServicioDTO {
    private Long id;

    private Long proyectoId;

    private String proyectoNombre;

    private Long servicioId;

    private String servicioNombre;

    @DecimalMin(value = "0.0", inclusive = false, message = "El precio acordado debe ser mayor que 0")
    private Double precioAcordado;

    @PositiveOrZero(message = "El costo estimado no puede ser negativo")
    private Double costoEstimado;

    @PositiveOrZero(message = "Las horas estimadas no pueden ser negativas")
    private Double horasEstimadas;

    private String observaciones;

    public ProyectoServicioDTO() {}

    public static ProyectoServicioDTO fromEntity(ProyectoServicio ps) {
        ProyectoServicioDTO dto = new ProyectoServicioDTO();
        dto.setId(ps.getId());
        dto.setProyectoId(ps.getProyecto().getId());
        dto.setProyectoNombre(ps.getProyecto().getNombre());
        dto.setServicioId(ps.getServicio().getId());
        dto.setServicioNombre(ps.getServicio().getNombre());
        dto.setPrecioAcordado(ps.getPrecioAcordado());
        dto.setCostoEstimado(ps.getCostoEstimado());
        dto.setHorasEstimadas(ps.getHorasEstimadas());
        dto.setObservaciones(ps.getObservaciones());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }

    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }

    public Long getServicioId() { return servicioId; }
    public void setServicioId(Long servicioId) { this.servicioId = servicioId; }

    public String getServicioNombre() { return servicioNombre; }
    public void setServicioNombre(String servicioNombre) { this.servicioNombre = servicioNombre; }

    public Double getPrecioAcordado() { return precioAcordado; }
    public void setPrecioAcordado(Double precioAcordado) { this.precioAcordado = precioAcordado; }

    public Double getCostoEstimado() { return costoEstimado; }
    public void setCostoEstimado(Double costoEstimado) { this.costoEstimado = costoEstimado; }

    public Double getHorasEstimadas() { return horasEstimadas; }
    public void setHorasEstimadas(Double horasEstimadas) { this.horasEstimadas = horasEstimadas; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Servicio getServicioReferencia() {
        Servicio s = new Servicio();
        s.setId(this.servicioId);
        return s;
    }
}