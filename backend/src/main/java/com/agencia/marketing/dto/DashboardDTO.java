package com.agencia.marketing.dto;

public class DashboardDTO {
    private Long tareasPendientes;
    private Long proyectosActivos;
    private Long pagosPendientes;
    private Object productividadPorUsuario;

    public DashboardDTO() {}

    public DashboardDTO(Long tareasPendientes, Long proyectosActivos,
                        Long pagosPendientes, Object productividadPorUsuario) {
        this.tareasPendientes = tareasPendientes;
        this.proyectosActivos = proyectosActivos;
        this.pagosPendientes = pagosPendientes;
        this.productividadPorUsuario = productividadPorUsuario;
    }

    public Long getTareasPendientes() { return tareasPendientes; }
    public void setTareasPendientes(Long tareasPendientes) { this.tareasPendientes = tareasPendientes; }

    public Long getProyectosActivos() { return proyectosActivos; }
    public void setProyectosActivos(Long proyectosActivos) { this.proyectosActivos = proyectosActivos; }

    public Long getPagosPendientes() { return pagosPendientes; }
    public void setPagosPendientes(Long pagosPendientes) { this.pagosPendientes = pagosPendientes; }

    public Object getProductividadPorUsuario() { return productividadPorUsuario; }
    public void setProductividadPorUsuario(Object productividadPorUsuario) { this.productividadPorUsuario = productividadPorUsuario; }
}
