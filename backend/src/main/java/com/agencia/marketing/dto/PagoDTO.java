package com.agencia.marketing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PagoDTO {
    private Long id;
    private String tipoMovimiento; // COBRO_CLIENTE, PAGO_EMPLEADO, ANTICIPO_EMPLEADO
    private Long clienteId;
    private String clienteNombre;
    private Long empleadoId;
    private String empleadoNombre;
    private Long proyectoId;
    private String proyectoNombre;

    @NotNull(message = "El monto total es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El monto total debe ser mayor que 0")
    private Double montoTotal;

    private Double montoPagado;
    private Double saldoPendiente;
    private String estado; // PENDIENTE, PARCIAL, PAGADO, CANCELADO
    private String tipoPagoEmpleado; // HOURLY, MONTHLY, BIWEEKLY, PER_PROJECT
    private String descripcion;
    private LocalDateTime fechaCreacion;
    private LocalDate fechaUltimoAbono;

    public PagoDTO() {}

    public PagoDTO(Long id, String tipoMovimiento,
                   Long clienteId, String clienteNombre,
                   Long empleadoId, String empleadoNombre,
                   Long proyectoId, String proyectoNombre,
                   Double montoTotal, Double montoPagado, Double saldoPendiente,
                   String estado, String tipoPagoEmpleado,
                   String descripcion, LocalDateTime fechaCreacion, LocalDate fechaUltimoAbono) {
        this.id = id;
        this.tipoMovimiento = tipoMovimiento;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.empleadoId = empleadoId;
        this.empleadoNombre = empleadoNombre;
        this.proyectoId = proyectoId;
        this.proyectoNombre = proyectoNombre;
        this.montoTotal = montoTotal;
        this.montoPagado = montoPagado;
        this.saldoPendiente = saldoPendiente;
        this.estado = estado;
        this.tipoPagoEmpleado = tipoPagoEmpleado;
        this.descripcion = descripcion;
        this.fechaCreacion = fechaCreacion;
        this.fechaUltimoAbono = fechaUltimoAbono;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public Long getEmpleadoId() { return empleadoId; }
    public void setEmpleadoId(Long empleadoId) { this.empleadoId = empleadoId; }
    public String getEmpleadoNombre() { return empleadoNombre; }
    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }
    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }
    public Double getMontoTotal() { return montoTotal; }
    public void setMontoTotal(Double montoTotal) { this.montoTotal = montoTotal; }
    public Double getMontoPagado() { return montoPagado; }
    public void setMontoPagado(Double montoPagado) { this.montoPagado = montoPagado; }
    public Double getSaldoPendiente() { return saldoPendiente; }
    public void setSaldoPendiente(Double saldoPendiente) { this.saldoPendiente = saldoPendiente; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getTipoPagoEmpleado() { return tipoPagoEmpleado; }
    public void setTipoPagoEmpleado(String tipoPagoEmpleado) { this.tipoPagoEmpleado = tipoPagoEmpleado; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDate getFechaUltimoAbono() { return fechaUltimoAbono; }
    public void setFechaUltimoAbono(LocalDate fechaUltimoAbono) { this.fechaUltimoAbono = fechaUltimoAbono; }
}
