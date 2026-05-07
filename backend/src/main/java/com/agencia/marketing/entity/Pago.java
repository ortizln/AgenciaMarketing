package com.agencia.marketing.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipoMovimiento; // COBRO_CLIENTE, PAGO_EMPLEADO, ANTICIPO_EMPLEADO

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente; // Para cobros a clientes

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario empleado; // Para pagos a empleados

    @ManyToOne
    @JoinColumn(name = "proyecto_id")
    private Proyecto proyecto; // Proyecto relacionado

    @Column(nullable = false)
    private Double montoTotal;

    @Column(nullable = false)
    private Double montoPagado = 0.0;

    @Column(nullable = false)
    private Double saldoPendiente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.PENDIENTE;

    @Enumerated(EnumType.STRING)
    private TipoPagoEmpleado tipoPagoEmpleado; // HOURLY, MONTHLY, BIWEEKLY, PER_PROJECT

    private String descripcion;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "fecha_ultimo_abono")
    private LocalDate fechaUltimoAbono;

    public enum TipoMovimiento {
        COBRO_CLIENTE,
        PAGO_EMPLEADO,
        ANTICIPO_EMPLEADO
    }

    public enum Estado {
        PENDIENTE,
        PARCIAL,
        PAGADO,
        CANCELADO
    }

    public enum TipoPagoEmpleado {
        HOURLY,
        MONTHLY,
        BIWEEKLY,
        PER_PROJECT
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TipoMovimiento getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(TipoMovimiento tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Usuario getEmpleado() { return empleado; }
    public void setEmpleado(Usuario empleado) { this.empleado = empleado; }

    public Proyecto getProyecto() { return proyecto; }
    public void setProyecto(Proyecto proyecto) { this.proyecto = proyecto; }

    public Double getMontoTotal() { return montoTotal; }
    public void setMontoTotal(Double montoTotal) {
        this.montoTotal = montoTotal;
        if (this.montoPagado != null) {
            this.saldoPendiente = this.montoTotal - this.montoPagado;
        }
    }

    public Double getMontoPagado() { return montoPagado; }
    public void setMontoPagado(Double montoPagado) {
        this.montoPagado = montoPagado;
        if (this.montoTotal != null) {
            this.saldoPendiente = this.montoTotal - this.montoPagado;
        }
    }

    public Double getSaldoPendiente() { return saldoPendiente; }
    public void setSaldoPendiente(Double saldoPendiente) { this.saldoPendiente = saldoPendiente; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public TipoPagoEmpleado getTipoPagoEmpleado() { return tipoPagoEmpleado; }
    public void setTipoPagoEmpleado(TipoPagoEmpleado tipoPagoEmpleado) { this.tipoPagoEmpleado = tipoPagoEmpleado; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaUltimoAbono() { return fechaUltimoAbono; }
    public void setFechaUltimoAbono(LocalDate fechaUltimoAbono) { this.fechaUltimoAbono = fechaUltimoAbono; }
}
