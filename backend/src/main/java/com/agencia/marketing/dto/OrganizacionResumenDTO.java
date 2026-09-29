package com.agencia.marketing.dto;

public class OrganizacionResumenDTO {
    private Long organizacionId;
    private String organizacionNombre;
    private long totalClientes;
    private long totalProyectos;
    private long totalUsuarios;
    private double totalFacturado;
    private double totalGastos;
    private double utilidad;

    public OrganizacionResumenDTO() {}

    public OrganizacionResumenDTO(Long organizacionId, String organizacionNombre, long totalClientes,
                                  long totalProyectos, long totalUsuarios, double totalFacturado,
                                  double totalGastos, double utilidad) {
        this.organizacionId = organizacionId;
        this.organizacionNombre = organizacionNombre;
        this.totalClientes = totalClientes;
        this.totalProyectos = totalProyectos;
        this.totalUsuarios = totalUsuarios;
        this.totalFacturado = totalFacturado;
        this.totalGastos = totalGastos;
        this.utilidad = utilidad;
    }

    public Long getOrganizacionId() { return organizacionId; }
    public void setOrganizacionId(Long organizacionId) { this.organizacionId = organizacionId; }

    public String getOrganizacionNombre() { return organizacionNombre; }
    public void setOrganizacionNombre(String organizacionNombre) { this.organizacionNombre = organizacionNombre; }

    public long getTotalClientes() { return totalClientes; }
    public void setTotalClientes(long totalClientes) { this.totalClientes = totalClientes; }

    public long getTotalProyectos() { return totalProyectos; }
    public void setTotalProyectos(long totalProyectos) { this.totalProyectos = totalProyectos; }

    public long getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(long totalUsuarios) { this.totalUsuarios = totalUsuarios; }

    public double getTotalFacturado() { return totalFacturado; }
    public void setTotalFacturado(double totalFacturado) { this.totalFacturado = totalFacturado; }

    public double getTotalGastos() { return totalGastos; }
    public void setTotalGastos(double totalGastos) { this.totalGastos = totalGastos; }

    public double getUtilidad() { return utilidad; }
    public void setUtilidad(double utilidad) { this.utilidad = utilidad; }
}