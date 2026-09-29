import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpResponse } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { FinanzaService } from '../../services/finanza.service';
import { ProyectoService } from '../../services/proyecto.service';
import { AuthService } from '../../services/auth.service';
import { AnaliticaService } from '../../services/analitica.service';
import { ReporteService } from '../../services/reporte.service';
import { ErrorService } from '../../services/error.service';
import { Proyecto } from '../../models/proyecto.model';
import { FinanzaResumen, CuentaPorCobrar } from '../../models/gasto.model';
import { KpiGlobal } from '../../models/kpi-global.model';
import { SeriePunto } from '../../models/serie-punto.model';
import { TareaEstado } from '../../models/tarea-estado.model';
import { TopServicio } from '../../models/top-servicio.model';
import { TopCliente } from '../../models/top-cliente.model';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reportes.component.html',
  styleUrls: ['./reportes.component.css']
})
export class ReportesComponent implements OnInit {
  activeTab: 'finanzas' | 'analisis' = 'finanzas';

  proyectos: Proyecto[] = [];
  selectedProyectoId = '';
  resumen: FinanzaResumen | null = null;
  categorias: { nombre: string; monto: number }[] = [];
  maxCategoriaMonto = 1;
  cuentasPorCobrar: CuentaPorCobrar[] = [];

  kpis: KpiGlobal | null = null;
  serieTemporal: SeriePunto[] = [];
  tareasEstado: TareaEstado[] = [];
  topServicios: TopServicio[] = [];
  topClientes: TopCliente[] = [];

  desde = '';
  hasta = '';
  periodo = 'MES';

  maxSerieValor = 1;
  maxTareas = 1;

  chartWidth = 800;
  chartHeight = 320;
  padLeft = 60;
  padTop = 15;
  padRight = 15;
  padBottom = 30;

  loadingResumen = false;
  loadingCxc = false;
  loadingAnalitica = false;
  loadingExport = false;
  errorMessage = '';

  constructor(
    private finanzaService: FinanzaService,
    private proyectoService: ProyectoService,
    private authService: AuthService,
    private analiticaService: AnaliticaService,
    private reporteService: ReporteService,
    private errorService: ErrorService
  ) {}

  ngOnInit() {
    this.initFechas();
    if (this.isAdminOrManager()) {
      this.loadProyectos();
      this.loadCuentasPorCobrar();
      this.loadAnalitica();
    } else {
      this.activeTab = 'analisis';
    }
  }

  setTab(tab: 'finanzas' | 'analisis') {
    this.activeTab = tab;
  }

  loadProyectos() {
    this.proyectoService.getAll().subscribe({
      next: (data) => this.proyectos = data,
      error: (err) => console.error('Error loading proyectos:', err)
    });
  }

  onSelectProyecto() {
    if (this.selectedProyectoId) {
      this.loadResumen(+this.selectedProyectoId);
    } else {
      this.resumen = null;
      this.categorias = [];
    }
  }

  loadResumen(proyectoId: number) {
    this.loadingResumen = true;
    this.errorMessage = '';
    this.finanzaService.resumenProyecto(proyectoId).subscribe({
      next: (data) => {
        this.resumen = data;
        const entries = Object.entries(data.gastosPorCategoria || {})
          .map(([nombre, monto]) => ({ nombre, monto }))
          .sort((a, b) => b.monto - a.monto);
        this.categorias = entries;
        this.maxCategoriaMonto = Math.max(1, ...entries.map(e => e.monto));
        this.loadingResumen = false;
      },
      error: (err) => {
        console.error('Error loading resumen:', err);
        this.errorMessage = 'No se pudo cargar el resumen financiero del proyecto.';
        this.loadingResumen = false;
      }
    });
  }

  loadCuentasPorCobrar() {
    this.loadingCxc = true;
    this.finanzaService.cuentasPorCobrar().subscribe({
      next: (data) => {
        this.cuentasPorCobrar = data;
        this.loadingCxc = false;
      },
      error: (err) => {
        console.error('Error loading cuentas por cobrar:', err);
        this.loadingCxc = false;
      }
    });
  }

  aplicarFiltros() {
    this.loadAnalitica();
  }

  loadAnalitica() {
    if (!this.isAdminOrManager()) return;
    this.loadingAnalitica = true;
    forkJoin({
      kpis: this.analiticaService.kpis(),
      serie: this.analiticaService.serieTemporal(this.desde, this.hasta, this.periodo),
      tareas: this.analiticaService.tareasPorEstado(this.desde, this.hasta),
      servicios: this.analiticaService.topServicios(5),
      clientes: this.analiticaService.topClientes(5)
    }).subscribe({
      next: (data) => {
        this.kpis = data.kpis;
        this.serieTemporal = data.serie;
        this.tareasEstado = data.tareas;
        this.topServicios = data.servicios;
        this.topClientes = data.clientes;
        this.computeScales();
        this.loadingAnalitica = false;
      },
      error: (err) => {
        console.error('Error loading analitica:', err);
        this.errorService.error('No se pudo cargar la información analítica.');
        this.loadingAnalitica = false;
      }
    });
  }

  exportarReporte(formato: 'CSV' | 'HTML') {
    if (!this.desde || !this.hasta) {
      this.errorService.error('Selecciona un rango de fechas antes de exportar.');
      return;
    }
    this.loadingExport = true;
    this.reporteService.getReporteFinanciero({ desde: this.desde, hasta: this.hasta, formato }).subscribe({
      next: (res) => {
        const ext = formato === 'CSV' ? '.csv' : '.html';
        const filename = this.filenameFromResponse(res, `reporte-financiero${ext}`);
        this.downloadBlob(res.body || '', filename, this.mimeType(formato));
        this.loadingExport = false;
        this.errorService.success(`Reporte financiero ${formato} exportado`);
      },
      error: (err) => {
        console.error('Error exporting report:', err);
        this.errorService.error('No se pudo exportar el reporte financiero.');
        this.loadingExport = false;
      }
    });
  }

  exportarCuentasCobrar() {
    this.loadingExport = true;
    this.reporteService.getCuentasCobrar('CSV').subscribe({
      next: (res) => {
        const filename = this.filenameFromResponse(res, 'cuentas-por-cobrar.csv');
        this.downloadBlob(res.body || '', filename, 'text/csv;charset=utf-8');
        this.loadingExport = false;
        this.errorService.success('Cuentas por cobrar exportadas');
      },
      error: (err) => {
        console.error('Error exporting cuentas por cobrar:', err);
        this.errorService.error('No se pudo exportar las cuentas por cobrar.');
        this.loadingExport = false;
      }
    });
  }

  private initFechas() {
    const hoy = new Date();
    const desde = new Date(hoy.getFullYear(), hoy.getMonth() - 11, 1);
    this.hasta = this.dateToString(hoy);
    this.desde = this.dateToString(desde);
  }

  private dateToString(d: Date): string {
    const mes = `${d.getMonth() + 1}`.padStart(2, '0');
    const dia = `${d.getDate()}`.padStart(2, '0');
    return `${d.getFullYear()}-${mes}-${dia}`;
  }

  private computeScales() {
    this.maxSerieValor = Math.max(1, ...this.serieTemporal.flatMap(p => [p.ingresos, p.gastos, p.rentabilidad]));
    this.maxTareas = Math.max(1, ...this.tareasEstado.map(t => t.total));
  }

  get plotWidth(): number {
    return this.chartWidth - this.padLeft - this.padRight;
  }

  get plotHeight(): number {
    return this.chartHeight - this.padTop - this.padBottom;
  }

  xPos(index: number): number {
    if (this.serieTemporal.length <= 1) return this.padLeft + this.plotWidth / 2;
    return this.padLeft + (index / (this.serieTemporal.length - 1)) * this.plotWidth;
  }

  yPos(value: number): number {
    return this.padTop + this.plotHeight - (value / this.maxSerieValor) * this.plotHeight;
  }

  polylinePoints(campo: 'ingresos' | 'gastos'): string {
    return this.serieTemporal
      .map((p, i) => `${this.xPos(i)},${this.yPos(p[campo])}`)
      .join(' ');
  }

  areaPoints(campo: 'ingresos' | 'gastos'): string {
    const fin = this.padLeft + this.plotWidth;
    const base = this.padTop + this.plotHeight;
    const puntos = this.polylinePoints(campo);
    return `${this.padLeft},${base} ${puntos} ${fin},${base}`;
  }

  get yTicks(): { label: string; y: number }[] {
    const ticks = 4;
    const arr: { label: string; y: number }[] = [];
    for (let i = 0; i <= ticks; i++) {
      const value = (this.maxSerieValor / ticks) * i;
      arr.push({ label: this.formatCompact(value), y: this.yPos(value) });
    }
    return arr;
  }

  formatCompact(value: number): string {
    const abs = Math.abs(value);
    if (abs >= 1000000) return `${(value / 1000000).toFixed(1)}M`;
    if (abs >= 1000) return `${(value / 1000).toFixed(1)}k`;
    return `${Math.round(value)}`;
  }

  tareasBarWidth(total: number): number {
    return this.maxTareas > 0 ? (total / this.maxTareas) * 100 : 0;
  }

  private filenameFromResponse(res: HttpResponse<string>, fallback: string): string {
    const cd = res.headers.get('Content-Disposition');
    if (cd) {
      const match = cd.match(/filename\*?=(?:UTF-8'')?"?([^";]+)"?/i);
      if (match && match[1]) return match[1];
    }
    return fallback;
  }

  private downloadBlob(content: string, filename: string, mime: string) {
    const blob = new Blob([content], { type: mime });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
    URL.revokeObjectURL(a.href);
  }

  private mimeType(formato: string): string {
    return formato === 'HTML' ? 'text/html;charset=utf-8' : 'text/csv;charset=utf-8';
  }

  barHeight(monto: number): number {
    return this.maxCategoriaMonto > 0 ? (monto / this.maxCategoriaMonto) * 100 : 0;
  }

  totalCxc(): number {
    return this.cuentasPorCobrar.reduce((sum, c) => sum + c.totalPendiente, 0);
  }

  flexGrow(monto: number): number {
    return this.maxCategoriaMonto > 0 ? monto / this.maxCategoriaMonto : 0.05;
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }
}