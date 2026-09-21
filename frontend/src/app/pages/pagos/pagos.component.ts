import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { PagoService } from '../../services/pago.service';
import { AuthService } from '../../services/auth.service';
import { UsuarioService } from '../../services/usuario.service';
import { ClienteService } from '../../services/cliente.service';
import { ProyectoService } from '../../services/proyecto.service';
import { Pago, Abono } from '../../models/pago.model';
import { Usuario } from '../../models/usuario.model';
import { Proyecto } from '../../models/proyecto.model';
import { Cliente } from '../../models/cliente.model';

@Component({
  selector: 'app-pagos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './pagos.component.html',
  styleUrls: ['./pagos.component.css']
})
export class PagosComponent implements OnInit {
  pagos: Pago[] = [];
  filteredPagos: Pago[] = [];
  empleados: Usuario[] = [];
  clientes: Cliente[] = [];
  proyectos: Proyecto[] = [];

  loading = false;
  errorMessage = '';

  filterTipo = '';
  filterEmpleado = '';
  filterEstado = '';

  totalPagado = 0;
  totalPendiente = 0;
  totalAnticipos = 0;
  miAcumulado = 0;

  showModal = false;
  showAbonoModal = false;
  showDeleteConfirm = false;
  modalType: 'cobro' | 'pago' | 'anticipo' = 'pago';
  selectedPago: Pago | null = null;
  pagoToDelete: Pago | null = null;

  newPago: Partial<Pago> = {
    montoTotal: 0,
    descripcion: '',
    tipoPagoEmpleado: 'MONTHLY'
  };

  newAbono: Partial<Abono> = {
    monto: 0,
    fecha: new Date().toISOString().split('T')[0],
    metodoPago: 'TRANSFERENCIA'
  };

  constructor(
    private pagoService: PagoService,
    private authService: AuthService,
    private usuarioService: UsuarioService,
    private clienteService: ClienteService,
    private proyectoService: ProyectoService
  ) {}

  ngOnInit() {
    if (this.isAdminOrManager()) {
      this.loadEmpleados();
      this.loadClientes();
      this.loadProyectos();
    }
    this.loadPagos();
  }

  loadPagos() {
    this.loading = true;
    this.errorMessage = '';
    this.pagoService.getAll().subscribe({
      next: (data) => {
        this.pagos = data;
        if (this.isEmployee()) {
          const currentUser = this.authService.getCurrentUser();
          const currentEmpleado = this.empleados.find(e => e.nombre === currentUser?.nombre);
          this.pagos = this.pagos.filter(p => p.empleadoId === currentEmpleado?.id);
        }
        this.filteredPagos = [...this.pagos];
        this.calculateTotals();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading pagos:', err);
        this.errorMessage = 'No se pudieron cargar los pagos. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  loadEmpleados() {
    this.usuarioService.getAll().subscribe({
      next: (data) => this.empleados = data,
      error: (err) => console.error('Error loading empleados:', err)
    });
  }

  loadClientes() {
    this.clienteService.getAll().subscribe({
      next: (data) => this.clientes = data,
      error: (err) => console.error('Error loading clientes:', err)
    });
  }

  loadProyectos() {
    this.proyectoService.getAll().subscribe({
      next: (data) => this.proyectos = data,
      error: (err) => console.error('Error loading proyectos:', err)
    });
  }

  calculateTotals() {
    this.totalPagado = this.pagos
      .filter(p => p.estado === 'PAGADO')
      .reduce((sum, p) => sum + (p.montoPagado || 0), 0);

    this.totalPendiente = this.pagos
      .filter(p => p.estado === 'PENDIENTE' || p.estado === 'PARCIAL')
      .reduce((sum, p) => sum + (p.saldoPendiente || 0), 0);

    this.totalAnticipos = this.pagos
      .filter(p => p.tipoMovimiento === 'ANTICIPO_EMPLEADO')
      .reduce((sum, p) => sum + (p.montoTotal || 0), 0);

    if (this.isEmployee()) {
      const currentUser = this.authService.getCurrentUser();
      const currentEmpleado = this.empleados.find(e => e.nombre === currentUser?.nombre);
      this.miAcumulado = this.pagos
        .filter(p => p.empleadoId === currentEmpleado?.id)
        .reduce((sum, p) => sum + (p.montoPagado || 0), 0);
    }
  }

  applyFilters() {
    this.filteredPagos = this.pagos.filter(p => {
      if (this.filterTipo && p.tipoMovimiento !== this.filterTipo) return false;
      if (this.filterEmpleado && p.empleadoId !== +this.filterEmpleado) return false;
      if (this.filterEstado && p.estado !== this.filterEstado) return false;
      return true;
    });
  }

  getTipoBadge(tipo: string): string {
    const map: {[key: string]: string} = {
      'COBRO_CLIENTE': 'badge-info',
      'PAGO_EMPLEADO': 'badge-primary',
      'ANTICIPO_EMPLEADO': 'badge-warning'
    };
    return map[tipo] || 'badge-info';
  }

  getStatusBadge(estado: string): string {
    const map: {[key: string]: string} = {
      'PAGADO': 'badge-success',
      'PENDIENTE': 'badge-warning',
      'PARCIAL': 'badge-info',
      'CANCELADO': 'badge-danger'
    };
    return map[estado] || 'badge-info';
  }

  openNewCobroModal() {
    this.modalType = 'cobro';
    this.newPago = { montoTotal: 0, descripcion: '', tipoPagoEmpleado: 'MONTHLY' };
    this.showModal = true;
  }

  openNewPagoModal() {
    this.modalType = 'pago';
    this.newPago = { montoTotal: 0, descripcion: '', tipoPagoEmpleado: 'MONTHLY' };
    this.showModal = true;
  }

  onTipoChange() {
    this.newPago = { montoTotal: 0, descripcion: '', tipoPagoEmpleado: 'MONTHLY' };
  }

  savePago() {
    if (this.modalType === 'cobro') {
      this.pagoService.crearCobroACliente(this.newPago as Pago).subscribe({
        next: () => {
          this.closeModal();
          this.loadPagos();
        },
        error: (err) => console.error('Error creating cobro:', err)
      });
    } else if (this.modalType === 'anticipo') {
      this.pagoService.crearAnticipoAEmpleado(this.newPago as Pago).subscribe({
        next: () => {
          this.closeModal();
          this.loadPagos();
        },
        error: (err) => console.error('Error creating anticipo:', err)
      });
    } else {
      this.pagoService.crearPagoAEmpleado(this.newPago as Pago).subscribe({
        next: () => {
          this.closeModal();
          this.loadPagos();
        },
        error: (err) => console.error('Error creating pago:', err)
      });
    }
  }

  openAbonoModal(pago: Pago) {
    this.selectedPago = pago;
    this.newAbono = {
      monto: pago.saldoPendiente,
      fecha: new Date().toISOString().split('T')[0],
      metodoPago: 'TRANSFERENCIA'
    };
    this.showAbonoModal = true;
  }

  saveAbono() {
    if (this.selectedPago) {
      this.pagoService.registrarAbono(this.selectedPago.id!, this.newAbono as Abono).subscribe({
        next: () => {
          this.closeAbonoModal();
          this.loadPagos();
        },
        error: (err) => console.error('Error creating abono:', err)
      });
    }
  }

  deletePago(pago: Pago) {
    this.pagoToDelete = pago;
    this.showDeleteConfirm = true;
  }

  confirmDeletePago() {
    if (this.pagoToDelete) {
      this.pagoService.delete(this.pagoToDelete.id!).subscribe({
        next: () => {
          this.loadPagos();
          this.showDeleteConfirm = false;
          this.pagoToDelete = null;
        },
        error: (err) => console.error('Error deleting pago:', err)
      });
    }
  }

  closeModal() {
    this.showModal = false;
    this.newPago = { montoTotal: 0, descripcion: '', tipoPagoEmpleado: 'MONTHLY' };
  }

  closeAbonoModal() {
    this.showAbonoModal = false;
    this.selectedPago = null;
    this.newAbono = { monto: 0, fecha: '', metodoPago: 'TRANSFERENCIA' };
  }

  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  isEmployee(): boolean {
    return this.authService.hasRole('EMPLEADO');
  }
}
