package com.agencia.marketing.service;

import com.agencia.marketing.dto.ClienteDTO;
import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private OrganizacionService organizacionService;

    public List<ClienteDTO> getAllClientes() {
        Long organizacionId = organizacionService.obtenerOrganizacionIdSiExiste();
        List<Cliente> clientes = (organizacionId != null)
                ? clienteRepository.findByOrganizacionIdOrderByNombreEmpresa(organizacionId)
                : clienteRepository.findAll();
        return clientes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ClienteDTO getClienteById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        organizacionService.validarAcceso(cliente);
        return convertToDTO(cliente);
    }

    @Transactional
    public ClienteDTO createCliente(ClienteDTO clienteDTO) {
        Cliente cliente = convertToEntity(clienteDTO);
        cliente.setOrganizacion(organizacionService.obtenerOrganizacionParaAsignacion());
        cliente = clienteRepository.save(cliente);
        auditoriaService.registrar("CREAR", "CLIENTE", cliente.getId(), "Cliente: " + cliente.getNombreEmpresa());
        return convertToDTO(cliente);
    }

    @Transactional
    public ClienteDTO updateCliente(Long id, ClienteDTO clienteDTO) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        organizacionService.validarAcceso(cliente);
        cliente.setNombreEmpresa(clienteDTO.getNombreEmpresa());
        cliente.setContactoNombre(clienteDTO.getContactoNombre());
        cliente.setContactoEmail(clienteDTO.getContactoEmail());
        cliente.setContactoTelefono(clienteDTO.getContactoTelefono());
        cliente.setDireccion(clienteDTO.getDireccion());
        cliente.setEstado(clienteDTO.getEstado());
        cliente = clienteRepository.save(cliente);
        auditoriaService.registrar("ACTUALIZAR", "CLIENTE", cliente.getId(), "Cliente: " + cliente.getNombreEmpresa());
        return convertToDTO(cliente);
    }

    @Transactional
    public void deleteCliente(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        organizacionService.validarAcceso(cliente);
        cliente.setEstado(Cliente.Estado.INACTIVO);
        clienteRepository.save(cliente);
        auditoriaService.registrar("INACTIVAR", "CLIENTE", id, "Cliente: " + cliente.getNombreEmpresa());
    }

    public Cliente getClienteEntityById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    private ClienteDTO convertToDTO(Cliente cliente) {
        return new ClienteDTO(
                cliente.getId(),
                cliente.getNombreEmpresa(),
                cliente.getContactoNombre(),
                cliente.getContactoEmail(),
                cliente.getContactoTelefono(),
                cliente.getDireccion(),
                cliente.getEstado()
        );
    }

    private Cliente convertToEntity(ClienteDTO clienteDTO) {
        Cliente cliente = new Cliente();
        cliente.setNombreEmpresa(clienteDTO.getNombreEmpresa());
        cliente.setContactoNombre(clienteDTO.getContactoNombre());
        cliente.setContactoEmail(clienteDTO.getContactoEmail());
        cliente.setContactoTelefono(clienteDTO.getContactoTelefono());
        cliente.setDireccion(clienteDTO.getDireccion());
        cliente.setEstado(clienteDTO.getEstado() != null ? clienteDTO.getEstado() : Cliente.Estado.ACTIVO);
        return cliente;
    }
}
