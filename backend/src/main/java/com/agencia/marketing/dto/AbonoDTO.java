package com.agencia.marketing.dto;

import java.time.LocalDate;

public class AbonoDTO {
    private Long id;
    private Long pagoId;
    private Double monto;
    private LocalDate fecha;
    private String notas;
    private String metodoPago; // EFECTIVO, TRANSFERENCIA, TARJETA_CREDITO, TARJETA_DEBITO, CHEQUE

    public AbonoDTO() {}

    public AbonoDTO(Long id, Long pagoId, Double monto, LocalDate fecha,
                    String notas, String metodoPago) {
        this.id = id;
        this.pagoId = pagoId;
        this.monto = monto;
        this.fecha = fecha;
        this.notas = notas;
        this.metodoPago = metodoPago;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPagoId() { return pagoId; }
    public void setPagoId(Long pagoId) { this.pagoId = pagoId; }
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
}
