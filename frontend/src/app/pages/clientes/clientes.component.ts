import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/cliente.model';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './clientes.component.html',
  styleUrls: ['./clientes.component.css']
})
export class ClientesComponent implements OnInit {
  clientes: Cliente[] = [];
  totalClients = 0;
  activeClients = 0;
  withProjects = 0;

  loading = false;
  errorMessage = '';
  searchTerm = '';

  showModal = false;
  showDeleteConfirm = false;
  saving = false;
  isEditing = false;
  selectedClient: any = {};
  clientToDelete: any = null;

  constructor(
    private authService: AuthService,
    private clienteService: ClienteService
  ) {}

  ngOnInit() {
    this.loadClientes();
  }

  loadClientes() {
    this.loading = true;
    this.errorMessage = '';
    this.clienteService.getAll().subscribe({
      next: (data) => {
        this.clientes = data;
        this.calculateStats();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading clientes:', err);
        this.errorMessage = 'No se pudieron cargar los clientes. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  applySearch() {
    if (!this.searchTerm.trim()) {
      this.clientes = this.clientes;
      this.calculateStats();
      return;
    }
    this.loadClientes();
  }

  calculateStats() {
    this.totalClients = this.clientes.length;
    this.activeClients = this.clientes.filter(c => c.estado === 'ACTIVO').length;
    this.withProjects = 0;
  }

  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  openNewClientModal() {
    this.isEditing = false;
    this.selectedClient = {
      nombreEmpresa: '',
      contactoNombre: '',
      contactoEmail: '',
      contactoTelefono: '',
      direccion: '',
      estado: 'ACTIVO'
    };
    this.showModal = true;
  }

  editClient(client: any) {
    this.isEditing = true;
    this.selectedClient = { ...client };
    this.showModal = true;
  }

  saveClient() {
    if (!this.selectedClient.nombreEmpresa) {
      return;
    }
    this.saving = true;
    if (this.isEditing) {
      this.clienteService.update(this.selectedClient.id, this.selectedClient).subscribe({
        next: () => {
          this.saving = false;
          this.showModal = false;
          this.selectedClient = {};
          this.loadClientes();
        },
        error: (err) => {
          console.error('Error updating client:', err);
          this.errorMessage = 'No se pudo actualizar el cliente.';
          this.saving = false;
        }
      });
    } else {
      this.clienteService.create(this.selectedClient).subscribe({
        next: () => {
          this.saving = false;
          this.showModal = false;
          this.selectedClient = {};
          this.loadClientes();
        },
        error: (err) => {
          console.error('Error creating client:', err);
          this.errorMessage = 'No se pudo crear el cliente.';
          this.saving = false;
        }
      });
    }
  }

  confirmDelete(client: any) {
    this.clientToDelete = client;
    this.showDeleteConfirm = true;
  }

  deleteClient() {
    if (this.clientToDelete?.id) {
      this.clienteService.delete(this.clientToDelete.id).subscribe({
        next: () => {
          this.showDeleteConfirm = false;
          this.clientToDelete = null;
          this.loadClientes();
        },
        error: (err) => {
          console.error('Error deleting client:', err);
          this.errorMessage = 'No se pudo eliminar el cliente.';
        }
      });
    }
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selectedClient = {};
    this.clientToDelete = null;
  }
}