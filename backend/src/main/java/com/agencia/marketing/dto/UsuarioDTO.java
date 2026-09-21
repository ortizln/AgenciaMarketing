package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.validation.OnCreate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class UsuarioDTO {
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email no válido")
    @Size(max = 100, message = "El email no puede superar 100 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria", groups = OnCreate.class)
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    private String password;

    @NotNull(message = "El rol es obligatorio")
    private Usuario.Rol rol;

    @NotNull(message = "El tipo de pago es obligatorio")
    private Usuario.TipoPago tipoPago;

    @PositiveOrZero(message = "El salario no puede ser negativo")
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
