package com.agencia.marketing.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "abonos")
public class Abono {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pago_id", nullable = false)
    private Pago pago;

    @Column(nullable = false)
    private Double monto;

    @Column(nullable = false)
    private LocalDate fecha;

    private String notas;

    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago = MetodoPago.EFECTIVO;

    public enum MetodoPago {
        EFECTIVO,
        TRANSFERENCIA,
        TARJETA_CREDITO,
        TARJETA_DEBITO,
        CHEQUE
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pago getPago() { return pago; }
    public void setPago(Pago pago) { this.pago = pago; }
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }
}
