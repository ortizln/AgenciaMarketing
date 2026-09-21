import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { UsuarioService } from '../../services/usuario.service';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './usuarios.component.html',
  styleUrls: ['./usuarios.component.css']
})
export class UsuariosComponent implements OnInit {
  usuarios: Usuario[] = [];
  totalUsers = 0;
  activeUsers = 0;
  managerCount = 0;
  employeeCount = 0;

  loading = false;
  errorMessage = '';

  showModal = false;
  showDeleteConfirm = false;
  saving = false;
  isEditing = false;
  selectedUser: any = {};
  userToDelete: any = null;

  constructor(
    private authService: AuthService,
    private usuarioService: UsuarioService
  ) {}

  ngOnInit() {
    this.loadUsuarios();
  }

  loadUsuarios() {
    this.loading = true;
    this.errorMessage = '';
    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios = data;
        this.calculateStats();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading usuarios:', err);
        this.errorMessage = 'No se pudieron cargar los usuarios. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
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
      password: '',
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
    this.selectedUser.password = '';
    this.showModal = true;
  }

  saveUser() {
    if (!this.selectedUser.nombre || !this.selectedUser.email) {
      return;
    }
    if (!this.isEditing && !this.selectedUser.password) {
      this.errorMessage = 'La contraseña es obligatoria para nuevos usuarios.';
      return;
    }
    this.saving = true;
    const payload = { ...this.selectedUser };
    if (this.isEditing && !payload.password) {
      delete payload.password;
    }
    if (this.isEditing) {
      this.usuarioService.update(this.selectedUser.id, payload).subscribe({
        next: () => {
          this.saving = false;
          this.showModal = false;
          this.selectedUser = {};
          this.loadUsuarios();
        },
        error: (err) => {
          console.error('Error updating user:', err);
          this.errorMessage = 'No se pudo actualizar el usuario.';
          this.saving = false;
        }
      });
    } else {
      this.usuarioService.create(payload).subscribe({
        next: () => {
          this.saving = false;
          this.showModal = false;
          this.selectedUser = {};
          this.loadUsuarios();
        },
        error: (err) => {
          console.error('Error creating user:', err);
          this.errorMessage = 'No se pudo crear el usuario.';
          this.saving = false;
        }
      });
    }
  }

  confirmDelete(user: any) {
    this.userToDelete = user;
    this.showDeleteConfirm = true;
  }

  deleteUser() {
    if (this.userToDelete?.id) {
      this.usuarioService.delete(this.userToDelete.id).subscribe({
        next: () => {
          this.loadUsuarios();
          this.showDeleteConfirm = false;
          this.userToDelete = null;
        },
        error: (err) => {
          console.error('Error deleting user:', err);
          this.errorMessage = 'No se pudo eliminar el usuario.';
        }
      });
    }
  }

  toggleUserStatus(user: any) {
    const nuevoEstado = user.estado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    this.usuarioService.update(user.id, { ...user, estado: nuevoEstado }).subscribe({
      next: () => this.loadUsuarios(),
      error: (err) => {
        console.error('Error toggling user status:', err);
        this.errorMessage = 'No se pudo cambiar el estado del usuario.';
      }
    });
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selectedUser = {};
    this.userToDelete = null;
  }
}
