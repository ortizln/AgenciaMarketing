package com.agencia.marketing.dto;

public class PortalResumenDTO {
    private Long clienteId;
    private String clienteNombre;
    private int proyectosActivos;
    private int proyectosTotal;
    private int tareasPendientes;
    private int entregablesEnRevision;
    private double pagosPorCobrar;
    private double pagosRecibidos;
    private double gastos;
    private double saldo;

    public PortalResumenDTO() {}

    public PortalResumenDTO(Long clienteId, String clienteNombre, int proyectosActivos, int proyectosTotal,
                            int tareasPendientes, int entregablesEnRevision, double pagosPorCobrar,
                            double pagosRecibidos, double gastos, double saldo) {
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.proyectosActivos = proyectosActivos;
        this.proyectosTotal = proyectosTotal;
        this.tareasPendientes = tareasPendientes;
        this.entregablesEnRevision = entregablesEnRevision;
        this.pagosPorCobrar = pagosPorCobrar;
        this.pagosRecibidos = pagosRecibidos;
        this.gastos = gastos;
        this.saldo = saldo;
    }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public int getProyectosActivos() { return proyectosActivos; }
    public void setProyectosActivos(int proyectosActivos) { this.proyectosActivos = proyectosActivos; }
    public int getProyectosTotal() { return proyectosTotal; }
    public void setProyectosTotal(int proyectosTotal) { this.proyectosTotal = proyectosTotal; }
    public int getTareasPendientes() { return tareasPendientes; }
    public void setTareasPendientes(int tareasPendientes) { this.tareasPendientes = tareasPendientes; }
    public int getEntregablesEnRevision() { return entregablesEnRevision; }
    public void setEntregablesEnRevision(int entregablesEnRevision) { this.entregablesEnRevision = entregablesEnRevision; }
    public double getPagosPorCobrar() { return pagosPorCobrar; }
    public void setPagosPorCobrar(double pagosPorCobrar) { this.pagosPorCobrar = pagosPorCobrar; }
    public double getPagosRecibidos() { return pagosRecibidos; }
    public void setPagosRecibidos(double pagosRecibidos) { this.pagosRecibidos = pagosRecibidos; }
    public double getGastos() { return gastos; }
    public void setGastos(double gastos) { this.gastos = gastos; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
}