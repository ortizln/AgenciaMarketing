import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ProspectoService } from '../../services/prospecto.service';
import { CotizacionService } from '../../services/cotizacion.service';
import { ContratoService } from '../../services/contrato.service';
import { ClienteService } from '../../services/cliente.service';
import { ProyectoService } from '../../services/proyecto.service';
import { UsuarioService } from '../../services/usuario.service';
import { ServicioService } from '../../services/servicio.service';
import { AuthService } from '../../services/auth.service';
import { ErrorService } from '../../services/error.service';
import { Prospecto, ProspectoKpis, ProspectoEstado, ProspectoFuente } from '../../models/prospecto.model';
import { Cotizacion, CotizacionRequest, CotizacionEstado, DetalleCotizacionRequest } from '../../models/cotizacion.model';
import { Contrato, ContratoRequest, ContratoEstado } from '../../models/contrato.model';
import { Cliente } from '../../models/cliente.model';
import { Proyecto } from '../../models/proyecto.model';
import { Usuario } from '../../models/usuario.model';
import { Servicio } from '../../models/servicio.model';

const PROSPECTO_ESTADOS: { valor: ProspectoEstado; etiqueta: string }[] = [
  { valor: 'NUEVO', etiqueta: 'Nuevo' },
  { valor: 'CONTACTADO', etiqueta: 'Contactado' },
  { valor: 'EN_NEGOCIACION', etiqueta: 'En negociación' },
  { valor: 'GANADO', etiqueta: 'Ganado' },
  { valor: 'PERDIDO', etiqueta: 'Perdido' },
  { valor: 'INACTIVO', etiqueta: 'Inactivo' }
];

const PROSPECTO_FUENTES: { valor: ProspectoFuente; etiqueta: string }[] = [
  { valor: 'SITIO_WEB', etiqueta: 'Sitio web' },
  { valor: 'REFERIDO', etiqueta: 'Referido' },
  { valor: 'LLAMADA', etiqueta: 'Llamada' },
  { valor: 'REDES_SOCIALES', etiqueta: 'Redes sociales' },
  { valor: 'EVENTO', etiqueta: 'Evento' },
  { valor: 'COLD_CALL', etiqueta: 'Cold call' },
  { valor: 'OTRO', etiqueta: 'Otro' }
];

const COTIZACION_ESTADOS: { valor: CotizacionEstado; etiqueta: string }[] = [
  { valor: 'BORRADOR', etiqueta: 'Borrador' },
  { valor: 'ENVIADA', etiqueta: 'Enviada' },
  { valor: 'ACEPTADA', etiqueta: 'Aceptada' },
  { valor: 'RECHAZADA', etiqueta: 'Rechazada' },
  { valor: 'VENCIDA', etiqueta: 'Vencida' },
  { valor: 'CANCELADA', etiqueta: 'Cancelada' }
];

const CONTRATO_ESTADOS: { valor: ContratoEstado; etiqueta: string }[] = [
  { valor: 'BORRADOR', etiqueta: 'Borrador' },
  { valor: 'ACTIVO', etiqueta: 'Activo' },
  { valor: 'COMPLETADO', etiqueta: 'Completado' },
  { valor: 'CANCELADO', etiqueta: 'Cancelado' }
];

@Component({
  selector: 'app-comercial',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './comercial.component.html',
  styleUrls: ['./comercial.component.css']
})
export class ComercialComponent implements OnInit {
  tabActivo: 'prospectos' | 'cotizaciones' | 'contratos' = 'prospectos';

  // Catálogos
  clientes: Cliente[] = [];
  proyectos: Proyecto[] = [];
  usuarios: Usuario[] = [];
  servicios: Servicio[] = [];

  // Prospectos
  prospectos: Prospecto[] = [];
  prospectoKpis: ProspectoKpis = {};
  prospectosEstados = PROSPECTO_ESTADOS;
  prospectosFuentes = PROSPECTO_FUENTES;
  filterProspectoEstado = '';
  loadingProspectos = false;

  // Cotizaciones
  cotizaciones: Cotizacion[] = [];
  cotizacionesEstados = COTIZACION_ESTADOS;
  filterCotizacionEstado = '';
  filterCotizacionProyecto = '';
  loadingCotizaciones = false;

  // Contratos
  contratos: Contrato[] = [];
  contratosEstados = CONTRATO_ESTADOS;
  filterContratoEstado = '';
  loadingContratos = false;

  // Modales prospectos
  showModalProspecto = false;
  editingProspecto: Prospecto | null = null;
  formProspecto: any = {};
  savingProspecto = false;

  // Modales cotizaciones
  showModalCotizacion = false;
  editingCotizacion: Cotizacion | null = null;
  formCotizacion: any = {};
  itemsCotizacion: DetalleCotizacionRequest[] = [];
  cotizacionesAceptadas: Cotizacion[] = [];
  savingCotizacion = false;

  // Modales contratos
  showModalContrato = false;
  editingContrato: Contrato | null = null;
  formContrato: any = {};
  savingContrato = false;

  // Confirm
  showConfirmDelete = false;
  deleteTarget: { tipo: 'prospecto' | 'cotizacion' | 'contrato'; id?: number; nombre?: string } | null = null;
  deleting = false;

  constructor(
    private prospectoService: ProspectoService,
    private cotizacionService: CotizacionService,
    private contratoService: ContratoService,
    private clienteService: ClienteService,
    private proyectoService: ProyectoService,
    private usuarioService: UsuarioService,
    private servicioService: ServicioService,
    private authService: AuthService,
    private errorService: ErrorService
  ) {}

  ngOnInit(): void {
    this.cargarCatalogos();
    this.cargarProspectos();
  }

  // Catálogos
  cargarCatalogos() {
    this.clienteService.getAll().subscribe({
      next: (d) => this.clientes = d,
      error: (e) => console.error(e)
    });
    this.proyectoService.getAll().subscribe({
      next: (d) => this.proyectos = d,
      error: (e) => console.error(e)
    });
    this.usuarioService.getAll().subscribe({
      next: (d) => this.usuarios = d.filter(u => u.estado === 'ACTIVO'),
      error: (e) => console.error(e)
    });
    this.servicioService.getAll().subscribe({
      next: (d) => this.servicios = d,
      error: (e) => console.error(e)
    });
  }

  cambiarTab(tab: 'prospectos' | 'cotizaciones' | 'contratos') {
    this.tabActivo = tab;
    if (tab === 'prospectos') this.cargarProspectos();
    if (tab === 'cotizaciones') this.cargarCotizaciones();
    if (tab === 'contratos') this.cargarContratos();
  }

  // ===== PROSPECTOS =====
  cargarProspectos() {
    this.loadingProspectos = true;
    this.prospectoService.listar(this.filterProspectoEstado || undefined).subscribe({
      next: (d) => {
        this.prospectos = d;
        this.loadingProspectos = false;
      },
      error: (e) => {
        this.errorService.error(this.extractError(e, 'No se pudieron cargar prospectos'));
        this.loadingProspectos = false;
      }
    });
    this.prospectoService.kpis().subscribe({
      next: (k) => this.prospectoKpis = k || {},
      error: (e) => console.error(e)
    });
  }

  applyProspectos() { this.cargarProspectos(); }
  resetProspectos() { this.filterProspectoEstado = ''; this.cargarProspectos(); }

  nuevoProspecto() {
    this.editingProspecto = null;
    this.formProspecto = {
      nombre: '',
      empresa: '',
      email: '',
      telefono: '',
      sector: '',
      fuente: 'SITIO_WEB',
      estado: 'NUEVO',
      valorEstimado: 0,
      probabilidad: 0,
      notas: '',
      asignadoAId: '',
      fechaProximoContacto: ''
    };
    this.showModalProspecto = true;
  }

  editarProspecto(p: Prospecto) {
    this.editingProspecto = p;
    this.formProspecto = {
      nombre: p.nombre || '',
      empresa: p.empresa || '',
      email: p.email || '',
      telefono: p.telefono || '',
      sector: p.sector || '',
      fuente: p.fuente,
      estado: p.estado,
      valorEstimado: p.valorEstimado ?? 0,
      probabilidad: p.probabilidad ?? 0,
      notas: p.notas || '',
      asignadoAId: p.asignadoAId ?? '',
      fechaProximoContacto: p.fechaProximoContacto || ''
    };
    this.showModalProspecto = true;
  }

  guardarProspecto() {
    if (!this.formProspecto.nombre) { this.errorService.error('Nombre es obligatorio'); return; }
    const dto: any = {
      nombre: this.formProspecto.nombre,
      empresa: this.formProspecto.empresa || undefined,
      email: this.formProspecto.email || undefined,
      telefono: this.formProspecto.telefono || undefined,
      sector: this.formProspecto.sector || undefined,
      fuente: this.formProspecto.fuente,
      estado: this.formProspecto.estado,
      valorEstimado: this.formProspecto.valorEstimado ? +this.formProspecto.valorEstimado : 0,
      probabilidad: this.formProspecto.probabilidad ? +this.formProspecto.probabilidad : 0,
      notas: this.formProspecto.notas || undefined,
      asignadoAId: this.formProspecto.asignadoAId ? +this.formProspecto.asignadoAId : undefined,
      fechaProximoContacto: this.formProspecto.fechaProximoContacto || undefined
    };
    this.savingProspecto = true;
    const obs = this.editingProspecto?.id
      ? this.prospectoService.actualizar(this.editingProspecto.id, dto)
      : this.prospectoService.crear(dto);
    obs.subscribe({
      next: () => {
        this.savingProspecto = false;
        this.errorService.success(this.editingProspecto ? 'Prospecto actualizado' : 'Prospecto creado');
        this.closeModalProspecto();
        this.cargarProspectos();
      },
      error: (e) => {
        this.savingProspecto = false;
        this.errorService.error(this.extractError(e, 'No se pudo guardar'));
      }
    });
  }

  cambiarEstadoProspecto(p: Prospecto, estado: ProspectoEstado) {
    const dto: any = {
      nombre: p.nombre,
      empresa: p.empresa,
      email: p.email,
      telefono: p.telefono,
      sector: p.sector,
      fuente: p.fuente,
      estado,
      valorEstimado: p.valorEstimado,
      probabilidad: p.probabilidad,
      notas: p.notas,
      asignadoAId: p.asignadoAId,
      fechaProximoContacto: p.fechaProximoContacto
    };
    this.prospectoService.actualizar(p.id, dto).subscribe({
      next: () => { this.errorService.success('Estado actualizado'); this.cargarProspectos(); },
      error: (e) => this.errorService.error(this.extractError(e, 'No se pudo cambiar estado'))
    });
  }

  puedeCrearCotizacionDesdeProspecto(p: Prospecto): boolean {
    return p.estado !== 'GANADO' && p.estado !== 'INACTIVO';
  }

  abrirCrearCotizacionDesdeProspecto(p: Prospecto) {
    this.nuevaCotizacion();
    this.formCotizacion.prospectoId = p.id;
    this.formCotizacion.clienteId = '';
  }

  confirmEliminar(tipo: 'prospecto' | 'cotizacion' | 'contrato', obj: any) {
    this.deleteTarget = { tipo, id: obj?.id, nombre: obj?.nombre || obj?.numero || obj?.titulo || '' };
    this.showConfirmDelete = true;
  }

  eliminarConfirmado() {
    if (!this.deleteTarget?.id) return;
    this.deleting = true;
    let obs: any;
    if (this.deleteTarget.tipo === 'prospecto') obs = this.prospectoService.eliminar(this.deleteTarget.id);
    if (this.deleteTarget.tipo === 'cotizacion') obs = this.cotizacionService.eliminar(this.deleteTarget.id);
    if (this.deleteTarget.tipo === 'contrato') obs = this.contratoService.eliminar(this.deleteTarget.id);
    obs.subscribe({
      next: () => {
        this.deleting = false;
        this.errorService.success('Eliminado');
        this.closeConfirmDelete();
        if (this.deleteTarget?.tipo === 'prospecto') this.cargarProspectos();
        if (this.deleteTarget?.tipo === 'cotizacion') this.cargarCotizaciones();
        if (this.deleteTarget?.tipo === 'contrato') this.cargarContratos();
      },
      error: (e: any) => {
        this.deleting = false;
        this.errorService.error(this.extractError(e, 'No se pudo eliminar'));
      }
    });
  }

  // ===== COTIZACIONES =====
  cargarCotizaciones() {
    this.loadingCotizaciones = true;
    this.cotizacionService.listar(
      this.filterCotizacionEstado || undefined,
      this.filterCotizacionProyecto ? +this.filterCotizacionProyecto : undefined
    ).subscribe({
      next: (d) => { this.cotizaciones = d; this.loadingCotizaciones = false; },
      error: (e) => { this.errorService.error(this.extractError(e, 'No se pudieron cargar cotizaciones')); this.loadingCotizaciones = false; }
    });
    this.cotizacionService.listar('ACEPTADA').subscribe({
      next: (d) => this.cotizacionesAceptadas = d,
      error: (e) => console.error(e)
    });
  }
  applyCotizaciones() { this.cargarCotizaciones(); }
  resetCotizaciones() { this.filterCotizacionEstado = ''; this.filterCotizacionProyecto = ''; this.cargarCotizaciones(); }

  nuevaCotizacion() {
    this.editingCotizacion = null;
    this.formCotizacion = {
      numero: '',
      proyectoId: '',
      clienteId: '',
      prospectoId: '',
      validezDias: 30,
      notas: ''
    };
    this.itemsCotizacion = [];
    this.agregarItemCotizacion();
    this.showModalCotizacion = true;
  }

  editarCotizacion(c: Cotizacion) {
    this.editingCotizacion = c;
    this.formCotizacion = {
      numero: c.numero,
      proyectoId: c.proyectoId ?? '',
      clienteId: c.clienteId ?? '',
      prospectoId: c.prospectoId ?? '',
      validezDias: c.validezDias ?? 30,
      notas: c.notas || ''
    };
    this.itemsCotizacion = (c.items || []).map(d => ({
      id: d.id,
      servicioId: d.servicioId,
      descripcion: d.descripcion || '',
      cantidad: d.cantidad || 1,
      precioUnitario: d.precioUnitario || 0,
      total: d.total || 0
    }));
    if (this.itemsCotizacion.length === 0) this.agregarItemCotizacion();
    this.showModalCotizacion = true;
  }

  agregarItemCotizacion() {
    this.itemsCotizacion.push({ servicioId: undefined, descripcion: '', cantidad: 1, precioUnitario: 0, total: 0 });
  }
  quitarItemCotizacion(i: number) {
    this.itemsCotizacion.splice(i, 1);
    if (this.itemsCotizacion.length === 0) this.agregarItemCotizacion();
    this.actualizarTotalesItems();
  }
  onServicioChangeItem(i: number) {
    const s = this.servicios.find(x => x.id === +this.itemsCotizacion[i].servicioId!);
    if (s) {
      this.itemsCotizacion[i].precioUnitario = s.precioBase ?? 0;
      this.itemsCotizacion[i].descripcion = this.itemsCotizacion[i].descripcion || s.nombre;
    }
    this.actualizarFilaItem(i);
  }
  actualizarFilaItem(i: number) {
    const cant = +this.itemsCotizacion[i].cantidad || 0;
    const pu = +this.itemsCotizacion[i].precioUnitario || 0;
    this.itemsCotizacion[i].total = Math.round((cant * pu) * 100) / 100;
    this.actualizarTotalesItems();
  }
  actualizarTotalesItems() {}

  totalCotizacion(): number {
    return this.itemsCotizacion.reduce((acc, it) => acc + (+it.total || 0), 0);
  }

  guardarCotizacion() {
    if (!this.formCotizacion.proyectoId || !this.formCotizacion.clienteId) {
      this.errorService.error('Proyecto y Cliente son obligatorios');
      return;
    }
    const items = this.itemsCotizacion.map(it => ({
      id: it.id,
      servicioId: it.servicioId ? +it.servicioId : undefined,
      descripcion: it.descripcion || undefined,
      cantidad: +it.cantidad || 0,
      precioUnitario: +it.precioUnitario || 0,
      total: +it.total || 0
    }));
    const dto: any = {
      proyectoId: +this.formCotizacion.proyectoId,
      clienteId: +this.formCotizacion.clienteId,
      prospectoId: this.formCotizacion.prospectoId ? +this.formCotizacion.prospectoId : undefined,
      validezDias: this.formCotizacion.validezDias ? +this.formCotizacion.validezDias : 30,
      notas: this.formCotizacion.notas || undefined,
      items
    };
    this.savingCotizacion = true;
    const obs = this.editingCotizacion?.id
      ? this.cotizacionService.actualizar(this.editingCotizacion.id, dto)
      : this.cotizacionService.crear(dto);
    obs.subscribe({
      next: () => {
        this.savingCotizacion = false;
        this.errorService.success(this.editingCotizacion ? 'Cotización actualizada' : 'Cotización creada');
        this.closeModalCotizacion();
        this.cargarCotizaciones();
      },
      error: (e) => {
        this.savingCotizacion = false;
        this.errorService.error(this.extractError(e, 'No se pudo guardar cotización'));
      }
    });
  }

  accionCotizacion(id: number, accion: 'enviar' | 'aceptar' | 'rechazar' | 'cancelar' | 'duplicar' | 'convertir') {
    let obs: any;
    if (accion === 'enviar') obs = this.cotizacionService.enviar(id);
    if (accion === 'aceptar') obs = this.cotizacionService.aceptar(id);
    if (accion === 'rechazar') obs = this.cotizacionService.rechazar(id);
    if (accion === 'cancelar') obs = this.cotizacionService.cancelar(id);
    if (accion === 'duplicar') obs = this.cotizacionService.duplicar(id);
    if (accion === 'convertir') obs = this.cotizacionService.convertirContrato(id);
    obs.subscribe({
      next: (res: any) => {
        this.errorService.success('Acción realizada');
        this.cargarCotizaciones();
        if (accion === 'convertir') {
          this.cambiarTab('contratos');
          this.cargarContratos();
        }
      },
      error: (e: any) => this.errorService.error(this.extractError(e, 'No se pudo realizar acción'))
    });
  }

  marcarVencidas() {
    this.cotizacionService.marcarVencidas().subscribe({
      next: () => { this.errorService.success('Cotizaciones actualizadas'); this.cargarCotizaciones(); },
      error: (e) => this.errorService.error(this.extractError(e, 'No se pudo marcar vencidas'))
    });
  }

  // ===== CONTRATOS =====
  cargarContratos() {
    this.loadingContratos = true;
    this.contratoService.listar(this.filterContratoEstado || undefined).subscribe({
      next: (d) => { this.contratos = d; this.loadingContratos = false; },
      error: (e) => { this.errorService.error(this.extractError(e, 'No se pudieron cargar contratos')); this.loadingContratos = false; }
    });
  }
  applyContratos() { this.cargarContratos(); }
  resetContratos() { this.filterContratoEstado = ''; this.cargarContratos(); }

  nuevoContrato() {
    this.editingContrato = null;
    this.formContrato = {
      proyectoId: '',
      clienteId: '',
      cotizacionId: '',
      monto: 0,
      condiciones: '',
      fechaInicio: '',
      fechaFin: ''
    };
    this.showModalContrato = true;
  }

  editarContrato(c: Contrato) {
    this.editingContrato = c;
    this.formContrato = {
      proyectoId: c.proyectoId ?? '',
      clienteId: c.clienteId ?? '',
      cotizacionId: c.cotizacionId ?? '',
      monto: c.monto ?? 0,
      condiciones: c.condiciones || '',
      fechaInicio: c.fechaInicio || '',
      fechaFin: c.fechaFin || ''
    };
    this.showModalContrato = true;
  }

  guardarContrato() {
    if (!this.formContrato.proyectoId || !this.formContrato.clienteId) {
      this.errorService.error('Proyecto y Cliente obligatorios');
      return;
    }
    if (this.formContrato.fechaInicio && this.formContrato.fechaFin) {
      const fi = new Date(this.formContrato.fechaInicio);
      const ff = new Date(this.formContrato.fechaFin);
      if (ff < fi) { this.errorService.error('Fecha fin no puede ser menor a fecha inicio'); return; }
    }
    const dto: any = {
      proyectoId: +this.formContrato.proyectoId,
      clienteId: +this.formContrato.clienteId,
      cotizacionId: this.formContrato.cotizacionId ? +this.formContrato.cotizacionId : undefined,
      monto: this.formContrato.monto ? +this.formContrato.monto : 0,
      condiciones: this.formContrato.condiciones || undefined,
      fechaInicio: this.formContrato.fechaInicio || undefined,
      fechaFin: this.formContrato.fechaFin || undefined
    };
    this.savingContrato = true;
    const obs = this.editingContrato?.id
      ? this.contratoService.actualizar(this.editingContrato.id, dto)
      : this.contratoService.crear(dto);
    obs.subscribe({
      next: () => {
        this.savingContrato = false;
        this.errorService.success(this.editingContrato ? 'Contrato actualizado' : 'Contrato creado');
        this.closeModalContrato();
        this.cargarContratos();
      },
      error: (e) => {
        this.savingContrato = false;
        this.errorService.error(this.extractError(e, 'No se pudo guardar contrato'));
      }
    });
  }

  accionContrato(id: number, accion: 'activar' | 'completar' | 'cancelar' | 'firmar') {
    let obs: any;
    if (accion === 'activar') obs = this.contratoService.activar(id);
    if (accion === 'completar') obs = this.contratoService.completar(id);
    if (accion === 'cancelar') obs = this.contratoService.cancelar(id);
    if (accion === 'firmar') {
      const hoy = new Date().toISOString().split('T')[0];
      obs = this.contratoService.firmar(id, hoy);
    }
    obs.subscribe({
      next: () => { this.errorService.success('Acción realizada'); this.cargarContratos(); },
      error: (e: any) => this.errorService.error(this.extractError(e, 'No se pudo realizar acción'))
    });
  }

  // ===== HELPERS =====
  kpiVal(v: any): number { return v ?? 0; }
  kpiPct(v: any): string { const n = v ?? 0; return (Math.round(n * 10) / 10).toString(); }
  kpiEstado(v: string): number {
    let key = v.toLowerCase();
    if (key === 'en_negociacion') key = 'enNegociacion';
    return this.kpiVal((this.prospectoKpis as any)[key]);
  }

  etiquetaProspectoEstado(v: string) { return this.prospectosEstados.find(x => x.valor === v)?.etiqueta || v; }
  badgeProspectoEstado(v: string): string {
    const map: any = { 'NUEVO': 'estado-nuevo', 'CONTACTADO': 'estado-contactado', 'EN_NEGOCIACION': 'estado-negociacion', 'GANADO': 'estado-ganado', 'PERDIDO': 'estado-perdido', 'INACTIVO': 'estado-inactivo' };
    return map[v] || 'estado-nuevo';
  }
  etiquetaFuente(v: string) { return this.prospectosFuentes.find(x => x.valor === v)?.etiqueta || v; }

  etiquetaCotEstado(v: string) { return this.cotizacionesEstados.find(x => x.valor === v)?.etiqueta || v; }
  badgeCotEstado(v: string): string {
    const map: any = { 'BORRADOR': 'estado-borrador', 'ENVIADA': 'estado-enviada', 'ACEPTADA': 'estado-aceptada', 'RECHAZADA': 'estado-rechazada', 'VENCIDA': 'estado-vencida', 'CANCELADA': 'estado-cancelada' };
    return map[v] || 'estado-borrador';
  }
  isVencida(c: Cotizacion): boolean {
    if (c.estado !== 'ENVIADA' || !c.fechaEmision || !c.validezDias) return false;
    const f = new Date(c.fechaEmision);
    f.setDate(f.getDate() + (c.validezDias || 0));
    return new Date() > f;
  }
  vencimiento(c: Cotizacion): string | null {
    if (c.fechaVencimiento) return c.fechaVencimiento;
    if (!c.fechaEmision || !c.validezDias) return null;
    const f = new Date(c.fechaEmision);
    f.setDate(f.getDate() + (c.validezDias || 0));
    const y = f.getFullYear(), m = String(f.getMonth()+1).padStart(2,'0'), d = String(f.getDate()).padStart(2,'0');
    return `${y}-${m}-${d}`;
  }

  etiquetaContEstado(v: string) { return this.contratosEstados.find(x => x.valor === v)?.etiqueta || v; }
  badgeContEstado(v: string): string {
    const map: any = { 'BORRADOR': 'estado-borrador', 'ACTIVO': 'estado-activo', 'COMPLETADO': 'estado-completado', 'CANCELADO': 'estado-cancelado' };
    return map[v] || 'estado-borrador';
  }

  isAdmin(): boolean { return this.authService.hasRole('ADMIN'); }
  isAdminOrManager(): boolean { return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER'); }

  formatCurrency(n: number | undefined | null): string {
    return (n ?? 0).toLocaleString('es-MX', { style: 'currency', currency: 'MXN' });
  }
  formatFecha(f: string | undefined | null): string {
    if (!f) return '—';
    const p = f.split('T')[0].split('-');
    if (p.length === 3) return `${p[2]}/${p[1]}/${p[0]}`;
    return f;
  }
  formatPct(n: number | undefined | null): string {
    const v = n ?? 0;
    return `${(Math.round(v * 10) / 10)}%`;
  }

  private extractError(err: any, fallback: string): string {
    const det = err?.error?.detalles;
    if (Array.isArray(det) && det.length > 0) return det.join('. ');
    return err?.error?.message || fallback;
  }

  closeModalProspecto() { this.showModalProspecto = false; this.editingProspecto = null; this.savingProspecto = false; }
  closeModalCotizacion() { this.showModalCotizacion = false; this.editingCotizacion = null; this.savingCotizacion = false; }
  closeModalContrato() { this.showModalContrato = false; this.editingContrato = null; this.savingContrato = false; }
  closeConfirmDelete() { this.showConfirmDelete = false; this.deleteTarget = null; this.deleting = false; }
}