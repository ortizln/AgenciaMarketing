package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Usuario;

public class UsuarioDTO {
    private Long id;
    private String nombre;
    private String email;
    private String password;
    private Usuario.Rol rol;
    private Usuario.TipoPago tipoPago;
    private Double salarioFijo;
    private Usuario.Estado estado;

    public UsuarioDTO() {}

    public UsuarioDTO(Long id, String nombre, String email, Usuario.Rol rol,
                      Usuario.TipoPago tipoPago, Double salarioFijo, Usuario.Estado estado) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
        this.tipoPago = tipoPago;
        this.salarioFijo = salarioFijo;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Usuario.Rol getRol() { return rol; }
    public void setRol(Usuario.Rol rol) { this.rol = rol; }

    public Usuario.TipoPago getTipoPago() { return tipoPago; }
    public void setTipoPago(Usuario.TipoPago tipoPago) { this.tipoPago = tipoPago; }

    public Double getSalarioFijo() { return salarioFijo; }
    public void setSalarioFijo(Double salarioFijo) { this.salarioFijo = salarioFijo; }

    public Usuario.Estado getEstado() { return estado; }
    public void setEstado(Usuario.Estado estado) { this.estado = estado; }
}
