package com.agencia.marketing.dto;

import com.agencia.marketing.entity.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClienteDTO {
    private Long id;

    @NotBlank(message = "El nombre de la empresa es obligatorio")
    @Size(max = 150, message = "El nombre de la empresa no puede superar 150 caracteres")
    private String nombreEmpresa;

    @Size(max = 100, message = "El nombre de contacto no puede superar 100 caracteres")
    private String contactoNombre;

    @Email(message = "Email de contacto no válido")
    @Size(max = 100, message = "El email no puede superar 100 caracteres")
    private String contactoEmail;

    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    private String contactoTelefono;

    @Size(max = 500, message = "La dirección no puede superar 500 caracteres")
    private String direccion;

    private Cliente.Estado estado;

    public ClienteDTO() {}

    public ClienteDTO(Long id, String nombreEmpresa, String contactoNombre,
                      String contactoEmail, String contactoTelefono, String direccion,
                      Cliente.Estado estado) {
        this.id = id;
        this.nombreEmpresa = nombreEmpresa;
        this.contactoNombre = contactoNombre;
        this.contactoEmail = contactoEmail;
        this.contactoTelefono = contactoTelefono;
        this.direccion = direccion;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreEmpresa() { return nombreEmpresa; }
    public void setNombreEmpresa(String nombreEmpresa) { this.nombreEmpresa = nombreEmpresa; }

    public String getContactoNombre() { return contactoNombre; }
    public void setContactoNombre(String contactoNombre) { this.contactoNombre = contactoNombre; }

    public String getContactoEmail() { return contactoEmail; }
    public void setContactoEmail(String contactoEmail) { this.contactoEmail = contactoEmail; }

    public String getContactoTelefono() { return contactoTelefono; }
    public void setContactoTelefono(String contactoTelefono) { this.contactoTelefono = contactoTelefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public Cliente.Estado getEstado() { return estado; }
    public void setEstado(Cliente.Estado estado) { this.estado = estado; }
}
