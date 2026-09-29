package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Organizacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class OrganizacionDTO {
    private Long id;

    @NotBlank(message = "El nombre de la organización es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    private String nombre;

    @Size(max = 200, message = "El nombre comercial no puede superar 200 caracteres")
    private String nombreComercial;

    @Size(max = 20, message = "El RUC no puede superar 20 caracteres")
    private String ruc;

    @Size(max = 250, message = "La dirección no puede superar 250 caracteres")
    private String direccion;

    @Size(max = 50, message = "El teléfono no puede superar 50 caracteres")
    private String telefono;

    @Size(max = 150, message = "El email no puede superar 150 caracteres")
    private String email;

    private Organizacion.Plan plan;
    private Boolean activo;
    private LocalDateTime fechaCreacion;

    private Long totalProyectos;
    private Long totalClientes;
    private Long totalUsuarios;

    public OrganizacionDTO() {}

    public OrganizacionDTO(Long id, String nombre, String nombreComercial, String ruc, String direccion,
                           String telefono, String email, Organizacion.Plan plan, Boolean activo,
                           LocalDateTime fechaCreacion, Long totalProyectos, Long totalClientes,
                           Long totalUsuarios) {
        this.id = id;
        this.nombre = nombre;
        this.nombreComercial = nombreComercial;
        this.ruc = ruc;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.plan = plan;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
        this.totalProyectos = totalProyectos;
        this.totalClientes = totalClientes;
        this.totalUsuarios = totalUsuarios;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getNombreComercial() { return nombreComercial; }
    public void setNombreComercial(String nombreComercial) { this.nombreComercial = nombreComercial; }

    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Organizacion.Plan getPlan() { return plan; }
    public void setPlan(Organizacion.Plan plan) { this.plan = plan; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Long getTotalProyectos() { return totalProyectos; }
    public void setTotalProyectos(Long totalProyectos) { this.totalProyectos = totalProyectos; }

    public Long getTotalClientes() { return totalClientes; }
    public void setTotalClientes(Long totalClientes) { this.totalClientes = totalClientes; }

    public Long getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(Long totalUsuarios) { this.totalUsuarios = totalUsuarios; }
}