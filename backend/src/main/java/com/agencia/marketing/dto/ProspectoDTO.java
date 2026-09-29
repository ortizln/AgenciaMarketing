package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Prospecto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProspectoDTO {

    private Long id;
    private String nombre;
    private String empresa;
    private String email;
    private String telefono;
    private String sector;
    private Prospecto.Fuente fuente;
    private Prospecto.Estado estado;
    private Double valorEstimado;
    private Integer probabilidad;
    private String notas;
    private Long asignadoAId;
    private String asignadoANombre;
    private LocalDate fechaProximoContacto;
    private LocalDateTime fechaCreacion;

    public ProspectoDTO() {
    }

    public ProspectoDTO(Long id, String nombre, String empresa, String email, String telefono, String sector,
                        Prospecto.Fuente fuente, Prospecto.Estado estado, Double valorEstimado, Integer probabilidad,
                        String notas, Long asignadoAId, String asignadoANombre, LocalDate fechaProximoContacto,
                        LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.empresa = empresa;
        this.email = email;
        this.telefono = telefono;
        this.sector = sector;
        this.fuente = fuente;
        this.estado = estado;
        this.valorEstimado = valorEstimado;
        this.probabilidad = probabilidad;
        this.notas = notas;
        this.asignadoAId = asignadoAId;
        this.asignadoANombre = asignadoANombre;
        this.fechaProximoContacto = fechaProximoContacto;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public Prospecto.Fuente getFuente() {
        return fuente;
    }

    public void setFuente(Prospecto.Fuente fuente) {
        this.fuente = fuente;
    }

    public Prospecto.Estado getEstado() {
        return estado;
    }

    public void setEstado(Prospecto.Estado estado) {
        this.estado = estado;
    }

    public Double getValorEstimado() {
        return valorEstimado;
    }

    public void setValorEstimado(Double valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    public Integer getProbabilidad() {
        return probabilidad;
    }

    public void setProbabilidad(Integer probabilidad) {
        this.probabilidad = probabilidad;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Long getAsignadoAId() {
        return asignadoAId;
    }

    public void setAsignadoAId(Long asignadoAId) {
        this.asignadoAId = asignadoAId;
    }

    public String getAsignadoANombre() {
        return asignadoANombre;
    }

    public void setAsignadoANombre(String asignadoANombre) {
        this.asignadoANombre = asignadoANombre;
    }

    public LocalDate getFechaProximoContacto() {
        return fechaProximoContacto;
    }

    public void setFechaProximoContacto(LocalDate fechaProximoContacto) {
        this.fechaProximoContacto = fechaProximoContacto;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
