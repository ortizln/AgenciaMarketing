import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { CalendarioService } from '../../services/calendario.service';
import { ProyectoService } from '../../services/proyecto.service';
import { UsuarioService } from '../../services/usuario.service';
import { AuthService } from '../../services/auth.service';
import { ErrorService } from '../../services/error.service';
import { CalendarioPublicacion, CalendarioPublicacionRequest, CalendarioEstado, CalendarioEstadoCount, PiezaContenido, RevisionContenido } from '../../models/calendario-publicacion.model';
import { Proyecto } from '../../models/proyecto.model';
import { Usuario } from '../../models/usuario.model';

export interface DiaCalendario {
  fecha: string;
  diaNumero: number;
  enMesActual: boolean;
  publicaciones: CalendarioPublicacion[];
}

const DIAS_SEMANA = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];

const CANALES_CONFIG = [
  { valor: 'INSTAGRAM', etiqueta: 'Instagram', icono: '📸' },
  { valor: 'FACEBOOK', etiqueta: 'Facebook', icono: '👍' },
  { valor: 'TIKTOK', etiqueta: 'TikTok', icono: '🎵' },
  { valor: 'LINKEDIN', etiqueta: 'LinkedIn', icono: '💼' },
  { valor: 'X', etiqueta: 'X (Twitter)', icono: '🐦' },
  { valor: 'YOUTUBE', etiqueta: 'YouTube', icono: '▶️' },
  { valor: 'GOOGLE_ADS', etiqueta: 'Google Ads', icono: '📢' },
  { valor: 'NEWSLETTER', etiqueta: 'Newsletter', icono: '📧' },
  { valor: 'BLOG', etiqueta: 'Blog', icono: '✍️' },
  { valor: 'OTRO', etiqueta: 'Otro', icono: '🗂️' }
];

const TIPOS_CONTENIDO_CONFIG = [
  { valor: 'REEL', etiqueta: 'Reel', icono: '🎬' },
  { valor: 'HISTORIA', etiqueta: 'Historia', icono: '👀' },
  { valor: 'POST', etiqueta: 'Post', icono: '🖼️' },
  { valor: 'CARRUSEL', etiqueta: 'Carrusel', icono: '🎠' },
  { valor: 'VIDEO', etiqueta: 'Video', icono: '🎥' },
  { valor: 'ARTICULO', etiqueta: 'Artículo', icono: '📄' },
  { valor: 'NEWSLETTER', etiqueta: 'Newsletter', icono: '📨' },
  { valor: 'ANUNCIO', etiqueta: 'Anuncio', icono: '💰' },
  { valor: 'OTRO', etiqueta: 'Otro', icono: '📌' }
];

const ESTADOS_CONFIG = [
  { valor: 'PLANEADA', etiqueta: 'Planeada' },
  { valor: 'EN_PREPARACION', etiqueta: 'En preparación' },
  { valor: 'EN_REVISION', etiqueta: 'En revisión' },
  { valor: 'APROBADA', etiqueta: 'Aprobada' },
  { valor: 'PUBLICADA', etiqueta: 'Publicada' },
  { valor: 'CANCELADA', etiqueta: 'Cancelada' }
];

@Component({
  selector: 'app-calendario',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './calendario.component.html',
  styleUrls: ['./calendario.component.css']
})
export class CalendarioComponent implements OnInit {
  diasSemana = DIAS_SEMANA;
  canales = CANALES_CONFIG;
  tiposContenido = TIPOS_CONTENIDO_CONFIG;
  estados = ESTADOS_CONFIG;

  publicaciones: CalendarioPublicacion[] = [];
  estadoCounts: CalendarioEstadoCount = {};
  proyectos: Proyecto[] = [];
  usuarios: Usuario[] = [];
  loading = false;
  errorMessage = '';

  vista: 'mes' | 'lista' = 'mes';
  mesActual: Date = new Date();

  filterProyecto = '';
  filterCanal = '';
  filterEstado = '';
  filterDesde = '';
  filterHasta = '';

  monthWeeks: DiaCalendario[][] = [];
  filteredPublications: CalendarioPublicacion[] = [];

  showFormModal = false;
  showDetailModal = false;
  showDeleteConfirm = false;
  saving = false;
  isEditing = false;
  formData: any = {};
  selectedPublicacion: any = null;
  publicacionToDelete: any = null;

  piezas: PiezaContenido[] = [];
  uploadingPieza = false;
  archivoPieza: File | null = null;
  descripcionPieza = '';

  showRevisionModal = false;
  piezaRevisionando: PiezaContenido | null = null;
  comentarioRevision = '';
  revisionesActuales: RevisionContenido[] = [];

  constructor(
    private calendarioService: CalendarioService,
    private proyectoService: ProyectoService,
    private usuarioService: UsuarioService,
    private authService: AuthService,
    private errorService: ErrorService
  ) {}

  ngOnInit() {
    this.loadEstados();
    this.loadProyectos();
    this.loadUsuarios();
    this.loadVista();
  }

  // ===== CARGA DE DATOS =====
  loadEstados() {
    this.calendarioService.getEstados().subscribe({
      next: (data) => this.estadoCounts = data,
      error: (err) => {
        console.error('Error loading estados:', err);
        this.estadoCounts = {};
      }
    });
  }

  loadProyectos() {
    this.proyectoService.getAll().subscribe({
      next: (data) => this.proyectos = data,
      error: (err) => console.error('Error loading proyectos:', err)
    });
  }

  loadUsuarios() {
    this.usuarioService.getAll().subscribe({
      next: (data) => this.usuarios = data.filter(u => u.estado === 'ACTIVO'),
      error: (err) => console.error('Error loading usuarios:', err)
    });
  }

  loadVista() {
    if (this.vista === 'mes') {
      this.loadMonth();
    } else {
      this.loadLista();
    }
  }

  loadMonth() {
    this.loading = true;
    this.errorMessage = '';
    const rango = this.rangoMes(this.mesActual);
    this.calendarioService.listar({
      proyectoId: this.filterProyecto ? +this.filterProyecto : undefined,
      desde: rango.desde,
      hasta: rango.hasta,
      estado: this.filterEstado || undefined
    }).subscribe({
      next: (data) => {
        this.publicaciones = this.filtrarCanalLocal(data, rango.desde, rango.hasta);
        this.buildMonthGrid();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading calendario mes:', err);
        this.errorMessage = 'No se pudieron cargar las publicaciones. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  loadLista() {
    this.loading = true;
    this.errorMessage = '';
    this.calendarioService.listar({
      proyectoId: this.filterProyecto ? +this.filterProyecto : undefined,
      desde: this.filterDesde || undefined,
      hasta: this.filterHasta || undefined,
      estado: this.filterEstado || undefined
    }).subscribe({
      next: (data) => {
        this.publicaciones = this.filtrarCanalLocal(data);
        this.filteredPublications = [...this.publicaciones];
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading calendario lista:', err);
        this.errorMessage = 'No se pudieron cargar las publicaciones. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  private filtrarCanalLocal(data: CalendarioPublicacion[], desde?: string, hasta?: string): CalendarioPublicacion[] {
    let result = data.filter(p => !this.filterCanal || p.canal === this.filterCanal);
    if (desde && hasta) {
      result = result.filter(p => p.fechaPublicacion >= desde && p.fechaPublicacion <= hasta);
    }
    return result;
  }

  // ===== VISTA MES =====
  cambiarMes(delta: number) {
    this.mesActual = new Date(this.mesActual.getFullYear(), this.mesActual.getMonth() + delta, 1);
    this.loadMonth();
  }

  irAlMesActual() {
    this.mesActual = new Date();
    this.loadMonth();
  }

  private rangoMes(fecha: Date): { desde: string; hasta: string } {
    const y = fecha.getFullYear();
    const m = fecha.getMonth();
    return {
      desde: `${y}-${this.pad(m + 1)}-01`,
      hasta: `${y}-${this.pad(m + 1)}-${this.pad(new Date(y, m + 1, 0).getDate())}`
    };
  }

  private buildMonthGrid() {
    const y = this.mesActual.getFullYear();
    const m = this.mesActual.getMonth();
    const ultimoDiaNum = new Date(y, m + 1, 0).getDate();
    const primerDow = new Date(y, m, 1).getDay();

    const inicio = new Date(y, m, 1 - primerDow);
    const celdas: DiaCalendario[] = [];
    for (let i = 0; i < 42; i++) {
      const d = new Date(inicio.getFullYear(), inicio.getMonth(), inicio.getDate() + i);
      const fechaISO = `${d.getFullYear()}-${this.pad(d.getMonth() + 1)}-${this.pad(d.getDate())}`;
      celdas.push({
        fecha: fechaISO,
        diaNumero: d.getDate(),
        enMesActual: d.getMonth() === m,
        publicaciones: this.publicaciones.filter(p => p.fechaPublicacion === fechaISO)
      });
    }

    this.monthWeeks = [];
    for (let i = 0; i < celdas.length; i += 7) {
      this.monthWeeks.push(celdas.slice(i, i + 7));
    }
  }

  private pad(n: number): string {
    return n < 10 ? `0${n}` : `${n}`;
  }

  // ===== FILTROS =====
  applyFilters() {
    this.loadVista();
  }

  resetFilters() {
    this.filterProyecto = '';
    this.filterCanal = '';
    this.filterEstado = '';
    this.filterDesde = '';
    this.filterHasta = '';
    this.loadVista();
  }

  switchVista(vista: 'mes' | 'lista') {
    this.vista = vista;
    this.loadVista();
  }

  // ===== KPIs =====
  get totalPublicaciones(): number {
    return Object.values(this.estadoCounts).reduce((acc, v) => acc + (v || 0), 0);
  }

  countEstado(estado: string): number {
    return this.estadoCounts[estado] ?? 0;
  }

  // ===== FORM NUEVO/EDITAR =====
  openNuevaPublicacion() {
    this.isEditing = false;
    this.formData = {
      proyectoId: '',
      canal: '',
      tipoContenido: '',
      titulo: '',
      descripcion: '',
      fechaPublicacion: '',
      horaPublicacion: '',
      asignadoAId: '',
      valorEconomico: 0
    };
    this.showFormModal = true;
  }

  openEditarPublicacion(pub: any) {
    this.isEditing = true;
    this.selectedPublicacion = pub;
    this.formData = {
      proyectoId: pub.proyectoId,
      canal: pub.canal,
      tipoContenido: pub.tipoContenido,
      titulo: pub.titulo,
      descripcion: pub.descripcion || '',
      fechaPublicacion: pub.fechaPublicacion,
      horaPublicacion: pub.horaPublicacion,
      asignadoAId: pub.asignadoAId || '',
      valorEconomico: pub.valorEconomico ?? 0
    };
    this.showFormModal = true;
  }

  saveForm() {
    if (!this.formData.proyectoId || !this.formData.canal || !this.formData.tipoContenido
        || !this.formData.titulo || !this.formData.fechaPublicacion || !this.formData.horaPublicacion) {
      this.errorService.error('Completa los campos obligatorios.');
      return;
    }
    const request: CalendarioPublicacionRequest = {
      proyectoId: +this.formData.proyectoId,
      canal: this.formData.canal,
      tipoContenido: this.formData.tipoContenido,
      titulo: this.formData.titulo,
      descripcion: this.formData.descripcion || undefined,
      fechaPublicacion: this.formData.fechaPublicacion,
      horaPublicacion: this.formData.horaPublicacion,
      asignadoAId: this.formData.asignadoAId ? +this.formData.asignadoAId : undefined,
      valorEconomico: this.formData.valorEconomico ?? 0
    };
    this.saving = true;
    const obs = this.isEditing && this.selectedPublicacion?.id
      ? this.calendarioService.actualizar(this.selectedPublicacion.id, request)
      : this.calendarioService.crear(request);
    obs.subscribe({
      next: () => {
        this.saving = false;
        this.errorService.success(this.isEditing ? 'Publicación actualizada' : 'Publicación creada');
        this.closeModal();
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error saving publicacion:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo guardar la publicación.'));
        this.saving = false;
        this.reloadTodo();
      }
    });
  }

  // ===== TRANSICIONES DE ESTADO =====
  private buildRequest(pub: any, estado?: CalendarioEstado): CalendarioPublicacionRequest {
    const request: CalendarioPublicacionRequest = {
      proyectoId: pub.proyectoId,
      canal: pub.canal,
      tipoContenido: pub.tipoContenido,
      titulo: pub.titulo,
      descripcion: pub.descripcion,
      fechaPublicacion: pub.fechaPublicacion,
      horaPublicacion: pub.horaPublicacion,
      asignadoAId: pub.asignadoAId,
      valorEconomico: pub.valorEconomico ?? 0
    };
    if (estado) request.estado = estado;
    return request;
  }

  cambiarEstado(pub: any, estado: CalendarioEstado) {
    this.calendarioService.actualizar(pub.id, this.buildRequest(pub, estado)).subscribe({
      next: () => {
        this.errorService.success(`Estado actualizado a ${this.etiquetaEstado(estado)}`);
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error changing estado:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo cambiar el estado.'));
      }
    });
  }

  publicar(pub: any) {
    this.calendarioService.publicar(pub.id).subscribe({
      next: () => {
        this.errorService.success('Publicación publicada');
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error publicando:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo publicar.'));
      }
    });
  }

  cancelar(pub: any) {
    this.calendarioService.cancelar(pub.id).subscribe({
      next: () => {
        this.errorService.success('Publicación cancelada');
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error cancelando:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo cancelar.'));
      }
    });
  }

  // ===== ELIMINAR =====
  confirmDelete(pub: any) {
    this.publicacionToDelete = pub;
    this.showDeleteConfirm = true;
  }

  deletePublicacion() {
    if (!this.publicacionToDelete?.id) return;
    this.calendarioService.eliminar(this.publicacionToDelete.id).subscribe({
      next: () => {
        this.errorService.success('Publicación eliminada');
        this.showDeleteConfirm = false;
        this.publicacionToDelete = null;
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error deleting publicacion:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo eliminar la publicación.'));
      }
    });
  }

  // ===== DETALLE Y PIEZAS =====
  openDetail(pub: any) {
    this.selectedPublicacion = pub;
    this.piezas = [];
    this.archivoPieza = null;
    this.descripcionPieza = '';
    this.showDetailModal = true;
    this.calendarioService.getById(pub.id).subscribe({
      next: (data) => {
        this.selectedPublicacion = data;
        this.loadPiezas();
      },
      error: (err) => {
        console.error('Error loading detalle:', err);
        this.selectedPublicacion = pub;
        this.loadPiezas();
      }
    });
  }

  loadPiezas() {
    if (!this.selectedPublicacion?.id) return;
    this.calendarioService.listarPiezas(this.selectedPublicacion.id).subscribe({
      next: (data) => this.piezas = data,
      error: (err) => {
        console.error('Error loading piezas:', err);
        this.errorService.error('No se pudieron cargar las piezas.');
      }
    });
  }

  onArchivoPiezaSeleccionado(event: any) {
    this.archivoPieza = event.target.files?.[0] ?? null;
  }

  subirPieza() {
    if (!this.selectedPublicacion?.id || !this.archivoPieza) return;
    this.uploadingPieza = true;
    this.calendarioService.subirPieza(
      this.selectedPublicacion.id,
      this.archivoPieza,
      this.descripcionPieza || undefined
    ).subscribe({
      next: () => {
        this.uploadingPieza = false;
        this.errorService.success('Pieza subida');
        this.archivoPieza = null;
        this.descripcionPieza = '';
        this.loadPiezas();
        this.refrescarPublicacion();
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error subiendo pieza:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo subir la pieza.'));
        this.uploadingPieza = false;
      }
    });
  }

  eliminarPieza(piezaId: number) {
    this.calendarioService.eliminarPieza(piezaId).subscribe({
      next: () => {
        this.errorService.success('Pieza eliminada');
        this.loadPiezas();
        this.refrescarPublicacion();
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error eliminando pieza:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo eliminar la pieza.'));
      }
    });
  }

  private refrescarPublicacion() {
    if (!this.selectedPublicacion?.id) return;
    this.calendarioService.getById(this.selectedPublicacion.id).subscribe({
      next: (data) => this.selectedPublicacion = data,
      error: (err) => console.error('Error refreshing publicacion:', err)
    });
  }

  // ===== REVISIONES =====
  abrirRevision(pieza: PiezaContenido) {
    this.piezaRevisionando = pieza;
    this.comentarioRevision = '';
    this.revisionesActuales = [];
    this.showRevisionModal = true;
    this.loadRevisiones(pieza.id!);
  }

  loadRevisiones(piezaId: number) {
    this.calendarioService.listarRevisiones(piezaId).subscribe({
      next: (data) => this.revisionesActuales = data,
      error: (err) => {
        console.error('Error loading revisiones:', err);
        this.errorService.error('No se pudieron cargar las revisiones.');
      }
    });
  }

  aprobarPieza() {
    this.revisarPieza('APROBADO', 'Pieza aprobada');
  }

  solicitarCambios() {
    this.revisarPieza('CAMBIOS_SOLICITADOS', 'Cambios solicitados');
  }

  private revisarPieza(estado: string, mensaje: string) {
    if (!this.piezaRevisionando?.id) return;
    this.calendarioService.crearRevision(this.piezaRevisionando.id, estado, this.comentarioRevision).subscribe({
      next: () => {
        this.errorService.success(mensaje);
        this.showRevisionModal = false;
        this.piezaRevisionando = null;
        this.comentarioRevision = '';
        this.revisionesActuales = [];
        this.loadPiezas();
        this.refrescarPublicacion();
        this.reloadTodo();
      },
      error: (err) => {
        console.error('Error revisando pieza:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo guardar la revisión.'));
      }
    });
  }

  getRevisionBadge(estado: string): string {
    return estado === 'APROBADO' ? 'estado-aprobada' : 'estado-enrevision';
  }

  toggleHistorial(pieza: PiezaContenido) {
    if (this.piezaRevisionando?.id === pieza.id) {
      this.piezaRevisionando = null;
      this.revisionesActuales = [];
    } else {
      this.abrirRevision(pieza);
    }
  }

  // ===== UI HELPERS =====
  getCanalConfig(canal: string) {
    return this.canales.find(c => c.valor === canal) || { valor: canal, etiqueta: canal, icono: '🗂️' };
  }

  getTipoConfig(tipo: string) {
    return this.tiposContenido.find(t => t.valor === tipo) || { valor: tipo, etiqueta: tipo, icono: '📌' };
  }

  etiquetaEstado(estado: string): string {
    return this.estados.find(e => e.valor === estado)?.etiqueta || estado;
  }

  getEstadoBadgeClass(estado: string): string {
    const map: { [k: string]: string } = {
      'PLANEADA': 'estado-planeada',
      'EN_PREPARACION': 'estado-enpreparacion',
      'EN_REVISION': 'estado-enrevision',
      'APROBADA': 'estado-aprobada',
      'PUBLICADA': 'estado-publicada',
      'CANCELADA': 'estado-cancelada'
    };
    return map[estado] || 'estado-planeada';
  }

  esEditable(pub: any): boolean {
    return this.isAdminOrManager() && pub.estado !== 'PUBLICADA' && pub.estado !== 'CANCELADA';
  }

  puedeEliminar(pub: any): boolean {
    return this.isAdminOrManager() && pub.estado !== 'PUBLICADA';
  }

  // ===== VALIDACIÓN DE ROLES =====
  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  // ===== OTROS =====
  private reloadTodo() {
    this.loadEstados();
    this.loadVista();
    this.refrescarPublicacion();
  }

  formatValor(valor: number | undefined | null): string {
    return (valor ?? 0).toLocaleString('es-MX', { style: 'currency', currency: 'MXN' });
  }

  formatFecha(fecha: string | undefined | null): string {
    if (!fecha) return '—';
    const [y, m, d] = fecha.split('T')[0].split('-');
    return `${d}/${m}/${y}`;
  }

  formatHora(hora: string | undefined | null): string {
    if (!hora) return '—';
    return hora.length >= 5 ? hora.substring(0, 5) : hora;
  }

  formatFechaHora(fecha: string | undefined | null): string {
    if (!fecha) return '—';
    const partes = fecha.split('T');
    const [y, m, d] = partes[0].split('-');
    const hora = partes[1] ? ` ${partes[1].substring(0, 5)}` : '';
    return `${d}/${m}/${y}${hora}`;
  }

  private extractErrorMessage(err: any, fallback: string): string {
    const details = err?.error?.detalles;
    if (Array.isArray(details) && details.length > 0) {
      return details.join('. ');
    }
    return err?.error?.message || fallback;
  }

  closeModal() {
    this.showFormModal = false;
    this.showDeleteConfirm = false;
    this.selectedPublicacion = null;
    this.publicacionToDelete = null;
    this.saving = false;
  }

  closeDetailModal() {
    this.showDetailModal = false;
    this.selectedPublicacion = null;
    this.piezas = [];
    this.archivoPieza = null;
    this.descripcionPieza = '';
  }

  closeRevisionModal() {
    this.showRevisionModal = false;
    this.piezaRevisionando = null;
    this.comentarioRevision = '';
    this.revisionesActuales = [];
  }
}