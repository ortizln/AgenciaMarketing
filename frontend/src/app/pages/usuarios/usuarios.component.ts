import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './usuarios.component.html',
  styleUrls: ['./usuarios.component.css']
})
export class UsuariosComponent implements OnInit {
  usuarios: any[] = [];
  totalUsers = 0;
  activeUsers = 0;
  managerCount = 0;
  employeeCount = 0;

  showModal = false;
  showDeleteConfirm = false;
  isEditing = false;
  selectedUser: any = {};
  userToDelete: any = null;

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.loadUsuarios();
  }

  loadUsuarios() {
    this.usuarios = [
      {
        id: 1,
        nombre: 'Administrador',
        email: 'admin@agencia.com',
        rol: 'ADMIN',
        estado: 'ACTIVO',
        tipoPago: 'FIJO',
        salarioFijo: 5000
      },
      {
        id: 2,
        nombre: 'Juan Pérez',
        email: 'juan@agencia.com',
        rol: 'MANAGER',
        estado: 'ACTIVO',
        tipoPago: 'FIJO',
        salarioFijo: 3000
      },
      {
        id: 3,
        nombre: 'María García',
        email: 'maria@agencia.com',
        rol: 'EMPLEADO',
        estado: 'ACTIVO',
        tipoPago: 'POR_TAREA',
        salarioFijo: null
      },
      {
        id: 4,
        nombre: 'Carlos López',
        email: 'carlos@agencia.com',
        rol: 'EMPLEADO',
        estado: 'ACTIVO',
        tipoPago: 'POR_TAREA',
        salarioFijo: null
      }
    ];
    this.calculateStats();
  }

  calculateStats() {
    this.totalUsers = this.usuarios.length;
    this.activeUsers = this.usuarios.filter(u => u.estado === 'ACTIVO').length;
    this.managerCount = this.usuarios.filter(u => u.rol === 'MANAGER').length;
    this.employeeCount = this.usuarios.filter(u => u.rol === 'EMPLEADO').length;
  }

  getRolBadge(rol: string): string {
    const badgeMap: { [key: string]: string } = {
      'ADMIN': 'badge-danger',
      'MANAGER': 'badge-warning',
      'EMPLEADO': 'badge-info'
    };
    return badgeMap[rol] || 'badge-info';
  }

  openNewUserModal() {
    this.isEditing = false;
    this.selectedUser = {
      nombre: '',
      email: '',
      rol: 'EMPLEADO',
      estado: 'ACTIVO',
      tipoPago: 'POR_TAREA',
      salarioFijo: null
    };
    this.showModal = true;
  }

  editUser(user: any) {
    this.isEditing = true;
    this.selectedUser = { ...user };
    this.showModal = true;
  }

  saveUser() {
    if (this.isEditing) {
      const index = this.usuarios.findIndex(u => u.id === this.selectedUser.id);
      if (index !== -1) {
        this.usuarios[index] = { ...this.selectedUser };
      }
    } else {
      this.selectedUser.id = this.usuarios.length + 1;
      this.usuarios.push({ ...this.selectedUser });
    }
    this.calculateStats();
    this.showModal = false;
    this.selectedUser = {};
  }

  confirmDelete(user: any) {
    this.userToDelete = user;
    this.showDeleteConfirm = true;
  }

  deleteUser() {
    if (this.userToDelete) {
      this.usuarios = this.usuarios.filter(u => u.id !== this.userToDelete.id);
      this.calculateStats();
      this.showDeleteConfirm = false;
      this.userToDelete = null;
    }
  }

  toggleUserStatus(user: any) {
    user.estado = user.estado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    this.calculateStats();
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selectedUser = {};
    this.userToDelete = null;
  }
}
