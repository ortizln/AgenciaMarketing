package com.agencia.marketing.dto;

public class DetalleCotizacionDTO {

    private Long id;
    private Long cotizacionId;
    private Long servicioId;
    private String servicioNombre;
    private String descripcion;
    private Integer cantidad;
    private Double precioUnitario;
    private Double total;

    public DetalleCotizacionDTO() {
    }

    public DetalleCotizacionDTO(Long id, Long cotizacionId, Long servicioId, String servicioNombre,
                                String descripcion, Integer cantidad, Double precioUnitario, Double total) {
        this.id = id;
        this.cotizacionId = cotizacionId;
        this.servicioId = servicioId;
        this.servicioNombre = servicioNombre;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCotizacionId() {
        return cotizacionId;
    }

    public void setCotizacionId(Long cotizacionId) {
        this.cotizacionId = cotizacionId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public String getServicioNombre() {
        return servicioNombre;
    }

    public void setServicioNombre(String servicioNombre) {
        this.servicioNombre = servicioNombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
