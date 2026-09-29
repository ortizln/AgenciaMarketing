import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { PortalService } from '../../services/portal.service';
import { AuthService } from '../../services/auth.service';
import { ErrorService } from '../../services/error.service';
import { PortalResumen, PortalProyecto, PortalEntregable, PortalRevision, PortalPago, PortalCalendario } from '../../models/portal.model';

const CANALES_CONFIG = [
  { valor: 'INSTAGRAM', etiqueta: 'Instagram' },
  { valor: 'FACEBOOK', etiqueta: 'Facebook' },
  { valor: 'TIKTOK', etiqueta: 'TikTok' },
  { valor: 'LINKEDIN', etiqueta: 'LinkedIn' },
  { valor: 'X', etiqueta: 'X (Twitter)' },
  { valor: 'YOUTUBE', etiqueta: 'YouTube' },
  { valor: 'GOOGLE_ADS', etiqueta: 'Google Ads' },
  { valor: 'NEWSLETTER', etiqueta: 'Newsletter' },
  { valor: 'BLOG', etiqueta: 'Blog' },
  { valor: 'OTRO', etiqueta: 'Otro' }
];

const TIPOS_CONTENIDO_CONFIG = [
  { valor: 'REEL', etiqueta: 'Reel' },
  { valor: 'HISTORIA', etiqueta: 'Historia' },
  { valor: 'POST', etiqueta: 'Post' },
  { valor: 'CARRUSEL', etiqueta: 'Carrusel' },
  { valor: 'VIDEO', etiqueta: 'Video' },
  { valor: 'ARTICULO', etiqueta: 'Artículo' },
  { valor: 'NEWSLETTER', etiqueta: 'Newsletter' },
  { valor: 'ANUNCIO', etiqueta: 'Anuncio' },
  { valor: 'OTRO', etiqueta: 'Otro' }
];

const CALENDARIO_ESTADOS: { valor: string; etiqueta: string }[] = [
  { valor: 'PLANEADA', etiqueta: 'Planeada' },
  { valor: 'EN_PREPARACION', etiqueta: 'En preparación' },
  { valor: 'EN_REVISION', etiqueta: 'En revisión' },
  { valor: 'APROBADA', etiqueta: 'Aprobada' },
  { valor: 'PUBLICADA', etiqueta: 'Publicada' },
  { valor: 'CANCELADA', etiqueta: 'Cancelada' }
];

const ENTREGABLE_ESTADOS: { valor: string; etiqueta: string }[] = [
  { valor: 'BORRADOR', etiqueta: 'Borrador' },
  { valor: 'EN_REVISION', etiqueta: 'En revisión' },
  { valor: 'CAMBIOS_SOLICITADOS', etiqueta: 'Cambios solicitados' },
  { valor: 'APROBADO', etiqueta: 'Aprobado' },
  { valor: 'RECHAZADO', etiqueta: 'Rechazado' }
];

const PROYECTO_ESTADOS: { valor: string; etiqueta: string }[] = [
  { valor: 'PENDIENTE', etiqueta: 'Pendiente' },
  { valor: 'EN_PROGRESO', etiqueta: 'En progreso' },
  { valor: 'FINALIZADO', etiqueta: 'Finalizado' },
  { valor: 'CANCELADO', etiqueta: 'Cancelado' }
];

const PAGO_ESTADOS: { valor: string; etiqueta: string }[] = [
  { valor: 'PENDIENTE', etiqueta: 'Pendiente' },
  { valor: 'PARCIAL', etiqueta: 'Pago parcial' },
  { valor: 'PAGADO', etiqueta: 'Pagado' },
  { valor: 'CANCELADO', etiqueta: 'Cancelado' }
];

type TargetAccion = PortalEntregable | PortalRevision;

@Component({
  selector: 'app-portal',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './portal.component.html',
  styleUrls: ['./portal.component.css']
})
export class PortalComponent implements OnInit {
  canales = CANALES_CONFIG;
  tiposContenido = TIPOS_CONTENIDO_CONFIG;
  calendarioEstados = CALENDARIO_ESTADOS;
  entregableEstados = ENTREGABLE_ESTADOS;
  proyectoEstados = PROYECTO_ESTADOS;
  pagoEstados = PAGO_ESTADOS;

  tabActivo: 'proyectos' | 'entregables' | 'revisiones' | 'pagos' | 'calendario' = 'proyectos';

  resumen: PortalResumen | null = null;
  proyectos: PortalProyecto[] = [];
  entregables: PortalEntregable[] = [];
  expandedEntregables: PortalEntregable[] = [];
  revisiones: PortalRevision[] = [];
  pagos: PortalPago[] = [];
  calendario: PortalCalendario[] = [];

  loading = true;
  errorGlobal = '';
  loadingEntregables = false;

  selectedProyectoId: number | null = null;
  filterEntregableProyecto = '';

  // Confirmación aprobar
  showAprobarConfirm = false;
  aprobarTarget: TargetAccion | null = null;
  saving = false;

  // Modal solicitar cambios
  showCambiosModal = false;
  cambiosTarget: TargetAccion | null = null;
  comentarioCambios = '';

  constructor(
    private portalService: PortalService,
    private authService: AuthService,
    private errorService: ErrorService
  ) {}

  ngOnInit() {
    if (!this.isCliente()) {
      this.loading = false;
      return;
    }
    this.cargarTodo();
  }

  cambiarTab(tab: 'proyectos' | 'entregables' | 'revisiones' | 'pagos' | 'calendario') {
    this.tabActivo = tab;
    if (tab === 'entregables' && this.entregables.length === 0) {
      this.cargarEntregables(this.filterEntregableProyecto ? +this.filterEntregableProyecto : undefined);
    }
    if (tab === 'revisiones' && this.revisiones.length === 0) this.cargarRevisiones();
    if (tab === 'pagos' && this.pagos.length === 0) this.cargarPagos();
    if (tab === 'calendario' && this.calendario.length === 0) this.cargarCalendario();
  }

  // ===== CARGA EN PARALELO =====
  cargarTodo() {
    this.loading = true;
    this.errorGlobal = '';
    this.cargarResumen();
    this.cargarProyectos();
    this.cargarPagos();
    this.cargarCalendario();
    this.cargarRevisiones();
  }

  reloadAll() {
    this.cargarResumen();
    this.cargarProyectos();
    this.cargarPagos();
    this.cargarCalendario();
    this.cargarRevisiones();
    this.cargarEntregables(this.filterEntregableProyecto ? +this.filterEntregableProyecto : undefined);
    if (this.selectedProyectoId != null) {
      this.cargarEntregablesProyecto(this.selectedProyectoId, true);
    }
  }

  cargarResumen() {
    this.portalService.resumen().subscribe({
      next: (d) => {
        this.resumen = d;
        this.terminarCargaGlobal();
      },
      error: (e) => {
        console.error('Error loading portal resumen:', e);
        this.errorGlobal = this.extractError(e, 'No se pudo cargar el resumen del portal.');
        this.terminarCargaGlobal();
      }
    });
  }

  cargarProyectos() {
    this.portalService.proyectos().subscribe({
      next: (d) => { this.proyectos = d; this.terminarCargaGlobal(); },
      error: (e) => {
        console.error('Error loading portal proyectos:', e);
        this.errorGlobal = this.extractError(e, 'No se pudieron cargar los proyectos.');
        this.terminarCargaGlobal();
      }
    });
  }

  cargarPagos() {
    this.portalService.pagos().subscribe({
      next: (d) => { this.pagos = d; this.terminarCargaGlobal(); },
      error: (e) => {
        console.error('Error loading portal pagos:', e);
        this.errorGlobal = this.extractError(e, 'No se pudieron cargar los pagos.');
        this.terminarCargaGlobal();
      }
    });
  }

  cargarCalendario() {
    this.portalService.calendario().subscribe({
      next: (d) => { this.calendario = d; this.terminarCargaGlobal(); },
      error: (e) => {
        console.error('Error loading portal calendario:', e);
        this.errorGlobal = this.extractError(e, 'No se pudieron cargar las publicaciones.');
        this.terminarCargaGlobal();
      }
    });
  }

  cargarRevisiones() {
    this.portalService.revisionesPendientes().subscribe({
      next: (d) => { this.revisiones = d; this.terminarCargaGlobal(); },
      error: (e) => {
        console.error('Error loading portal revisiones:', e);
        this.errorGlobal = this.extractError(e, 'No se pudieron cargar las revisiones pendientes.');
        this.terminarCargaGlobal();
      }
    });
  }

  private terminadaGlobal = 0;
  private terminarCargaGlobal() {
    this.terminadaGlobal++;
    if (this.terminadaGlobal >= 5) {
      this.loading = false;
    }
  }

  cargarEntregables(proyectoId?: number) {
    this.loadingEntregables = true;
    this.portalService.entregables(proyectoId).subscribe({
      next: (d) => {
        this.entregables = d;
        this.loadingEntregables = false;
      },
      error: (e) => {
        console.error('Error loading portal entregables:', e);
        this.errorService.error(this.extractError(e, 'No se pudieron cargar los entregables.'));
        this.loadingEntregables = false;
      }
    });
  }

  // ===== PROYECTOS =====
  toggleVerEntregables(p: PortalProyecto) {
    if (this.selectedProyectoId === p.id) {
      this.selectedProyectoId = null;
      this.expandedEntregables = [];
      return;
    }
    this.selectedProyectoId = p.id;
    this.cargarEntregablesProyecto(p.id, false);
  }

  cargarEntregablesProyecto(proyectoId: number, silencioso: boolean) {
    if (!silencioso) this.loadingEntregables = true;
    this.portalService.entregables(proyectoId).subscribe({
      next: (d) => {
        this.expandedEntregables = d;
        this.loadingEntregables = false;
      },
      error: (e) => {
        console.error('Error loading portal entregables de proyecto:', e);
        this.errorService.error(this.extractError(e, 'No se pudieron cargar los entregables del proyecto.'));
        this.loadingEntregables = false;
      }
    });
  }

  onFilterEntregables() {
    this.cargarEntregables(this.filterEntregableProyecto ? +this.filterEntregableProyecto : undefined);
  }

  // ===== APROBAR / SOLICITAR CAMBIOS =====
  private idDe(target: TargetAccion): number {
    const e = target as PortalEntregable;
    const r = target as PortalRevision;
    return (e.id ?? r.entregableId)!;
  }

  confirmarAprobar(target: TargetAccion) {
    this.aprobarTarget = target;
    this.showAprobarConfirm = true;
  }

  aprobarEntregable() {
    if (!this.aprobarTarget) return;
    const id = this.idDe(this.aprobarTarget);
    this.saving = true;
    this.portalService.aprobarEntregable(id).subscribe({
      next: () => {
        this.saving = false;
        this.errorService.success('Entregable aprobado');
        this.closeAprobar();
        this.reloadAll();
      },
      error: (e) => {
        console.error('Error aprobando entregable:', e);
        this.saving = false;
        this.errorService.error(this.extractError(e, 'No se pudo aprobar el entregable.'));
        this.reloadAll();
      }
    });
  }

  abrirSolicitarCambios(target: TargetAccion) {
    this.cambiosTarget = target;
    this.comentarioCambios = '';
    this.showCambiosModal = true;
  }

  solicitarCambios() {
    if (!this.cambiosTarget) return;
    if (!this.comentarioCambios || !this.comentarioCambios.trim()) {
      this.errorService.error('Escribe un comentario describiendo los cambios solicitados.');
      return;
    }
    const id = this.idDe(this.cambiosTarget);
    this.saving = true;
    this.portalService.solicitarCambios(id, this.comentarioCambios.trim()).subscribe({
      next: () => {
        this.saving = false;
        this.errorService.success('Cambios solicitados');
        this.closeCambios();
        this.reloadAll();
      },
      error: (e) => {
        console.error('Error solicitando cambios:', e);
        this.saving = false;
        this.errorService.error(this.extractError(e, 'No se pudo solicitar los cambios.'));
        this.reloadAll();
      }
    });
  }

  // ===== HELPERS UI =====
  isCliente(): boolean {
    return this.authService.hasRole('CLIENTE');
  }

  puedeAccionar(estado: string): boolean {
    return estado === 'EN_REVISION' || estado === 'CAMBIOS_SOLICITADOS';
  }

  etiquetaEstadoEntregable(v: string): string {
    return this.entregableEstados.find(e => e.valor === v)?.etiqueta || v;
  }

  badgeEntregable(v: string): string {
    const map: { [k: string]: string } = {
      'BORRADOR': 'estado-borrador',
      'EN_REVISION': 'estado-enrevision',
      'CAMBIOS_SOLICITADOS': 'estado-cambios',
      'APROBADO': 'estado-aprobada',
      'RECHAZADO': 'estado-rechazada'
    };
    return map[v] || 'estado-borrador';
  }

  etiquetaEstadoProyecto(v: string): string {
    return this.proyectoEstados.find(e => e.valor === v)?.etiqueta || v;
  }

  badgeProyecto(v: string): string {
    const map: { [k: string]: string } = {
      'PENDIENTE': 'estado-pendiente',
      'EN_PROGRESO': 'estado-enprogreso',
      'FINALIZADO': 'estado-finalizado',
      'CANCELADO': 'estado-cancelada'
    };
    return map[v] || 'estado-pendiente';
  }

  etiquetaEstadoPago(v: string): string {
    return this.pagoEstados.find(e => e.valor === v)?.etiqueta || v;
  }

  badgePago(v: string): string {
    const map: { [k: string]: string } = {
      'PENDIENTE': 'estado-pendiente',
      'PARCIAL': 'estado-parcial',
      'PAGADO': 'estado-finalizado',
      'CANCELADO': 'estado-cancelada'
    };
    return map[v] || 'estado-pendiente';
  }

  etiquetaEstadoCalendario(v: string): string {
    return this.calendarioEstados.find(e => e.valor === v)?.etiqueta || v;
  }

  badgeCalendario(v: string): string {
    const map: { [k: string]: string } = {
      'PLANEADA': 'estado-planeada',
      'EN_PREPARACION': 'estado-enpreparacion',
      'EN_REVISION': 'estado-enrevision',
      'APROBADA': 'estado-aprobada',
      'PUBLICADA': 'estado-publicada',
      'CANCELADA': 'estado-cancelada'
    };
    return map[v] || 'estado-planeada';
  }

  etiquetaCanal(v: string): string {
    return this.canales.find(c => c.valor === v)?.etiqueta || v;
  }

  etiquetaTipo(v: string): string {
    return this.tiposContenido.find(t => t.valor === v)?.etiqueta || v;
  }

  formatCurrency(n: number | undefined | null): string {
    return (n ?? 0).toLocaleString('es-MX', { style: 'currency', currency: 'MXN' });
  }

  formatFecha(f: string | undefined | null): string {
    if (!f) return '—';
    const p = f.split('T')[0].split('-');
    if (p.length === 3) return `${p[2]}/${p[1]}/${p[0]}`;
    return f;
  }

  formatHora(h: string | undefined | null): string {
    if (!h) return '—';
    return h.length >= 5 ? h.substring(0, 5) : h;
  }

  formatFechaHora(f: string | undefined | null): string {
    if (!f) return '—';
    const partes = f.split('T');
    const p = partes[0].split('-');
    const hora = partes[1] ? ` ${partes[1].substring(0, 5)}` : '';
    if (p.length === 3) return `${p[2]}/${p[1]}/${p[0]}${hora}`;
    return f;
  }

  etiquetaAccionRevision(v: string | undefined | null): string {
    const map: { [k: string]: string } = {
      'APROBAR': 'Aprobado',
      'SOLICITAR_CAMBIOS': 'Cambios solicitados',
      'ENVIAR_REVISION': 'Enviado a revisión',
      'RECHAZAR': 'Rechazado'
    };
    return v ? (map[v] || v) : '—';
  }

  private extractError(err: any, fallback: string): string {
    const det = err?.error?.detalles;
    if (Array.isArray(det) && det.length > 0) return det.join('. ');
    return err?.error?.message || fallback;
  }

  nombreTarget(t: TargetAccion): string {
    const e = t as PortalEntregable;
    const r = t as PortalRevision;
    return e.nombre || r.entregableNombre || '';
  }

  closeAprobar() {
    this.showAprobarConfirm = false;
    this.aprobarTarget = null;
    this.saving = false;
  }

  closeCambios() {
    this.showCambiosModal = false;
    this.cambiosTarget = null;
    this.comentarioCambios = '';
    this.saving = false;
  }
}