import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './clientes.component.html',
  styleUrls: ['./clientes.component.css']
})
export class ClientesComponent implements OnInit {
  clientes: any[] = [];
  totalClients = 0;
  activeClients = 0;
  withProjects = 0;

  showModal = false;
  showDeleteConfirm = false;
  isEditing = false;
  selectedClient: any = {};
  clientToDelete: any = null;

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.loadClientes();
  }

  loadClientes() {
    this.clientes = [
      {
        id: 1,
        nombreEmpresa: 'Empresa ABC S.A.',
        contactoNombre: 'Roberto Díaz',
        contactoEmail: 'roberto@empresaabc.com',
        contactoTelefono: '555-0101',
        direccion: 'Av. Principal 123, Ciudad',
        estado: 'ACTIVO'
      },
      {
        id: 2,
        nombreEmpresa: 'Tech Solutions Inc.',
        contactoNombre: 'Ana Martínez',
        contactoEmail: 'ana@techsolutions.com',
        contactoTelefono: '555-0202',
        direccion: 'Calle Innovación 456, Tech Park',
        estado: 'ACTIVO'
      },
      {
        id: 3,
        nombreEmpresa: 'Global Marketing Co.',
        contactoNombre: 'Luis Fernández',
        contactoEmail: 'luis@globalmarketing.com',
        contactoTelefono: '555-0303',
        direccion: 'Plaza Central 789, Business District',
        estado: 'ACTIVO'
      }
    ];
    this.calculateStats();
  }

  calculateStats() {
    this.totalClients = this.clientes.length;
    this.activeClients = this.clientes.filter(c => c.estado === 'ACTIVO').length;
    this.withProjects = 2;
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
    if (this.isEditing) {
      const index = this.clientes.findIndex(c => c.id === this.selectedClient.id);
      if (index !== -1) {
        this.clientes[index] = { ...this.selectedClient };
      }
    } else {
      this.selectedClient.id = this.clientes.length + 1;
      this.clientes.push({ ...this.selectedClient });
    }
    this.calculateStats();
    this.showModal = false;
    this.selectedClient = {};
  }

  confirmDelete(client: any) {
    this.clientToDelete = client;
    this.showDeleteConfirm = true;
  }

  deleteClient() {
    if (this.clientToDelete) {
      this.clientes = this.clientes.filter(c => c.id !== this.clientToDelete.id);
      this.calculateStats();
      this.showDeleteConfirm = false;
      this.clientToDelete = null;
    }
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selectedClient = {};
    this.clientToDelete = null;
  }
}
