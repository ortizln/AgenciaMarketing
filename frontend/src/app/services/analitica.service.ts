import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SeriePunto } from '../models/serie-punto.model';
import { TareaEstado } from '../models/tarea-estado.model';
import { TopServicio } from '../models/top-servicio.model';
import { TopCliente } from '../models/top-cliente.model';
import { KpiGlobal } from '../models/kpi-global.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AnaliticaService {
  private apiUrl = `${environment.apiUrl}/analitica`;

  constructor(private http: HttpClient) {}

  serieTemporal(desde: string, hasta: string, periodo: string): Observable<SeriePunto[]> {
    const params = new HttpParams()
      .set('desde', desde)
      .set('hasta', hasta)
      .set('periodo', periodo);
    return this.http.get<SeriePunto[]>(`${this.apiUrl}/serie-temporal`, { params });
  }

  tareasPorEstado(desde: string, hasta: string): Observable<TareaEstado[]> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<TareaEstado[]>(`${this.apiUrl}/tareas-por-estado`, { params });
  }

  topServicios(limite: number = 5): Observable<TopServicio[]> {
    const params = new HttpParams().set('limite', limite);
    return this.http.get<TopServicio[]>(`${this.apiUrl}/top-servicios-rentabilidad`, { params });
  }

  topClientes(limite: number = 5): Observable<TopCliente[]> {
    const params = new HttpParams().set('limite', limite);
    return this.http.get<TopCliente[]>(`${this.apiUrl}/top-clientes`, { params });
  }

  kpis(): Observable<KpiGlobal> {
    return this.http.get<KpiGlobal>(`${this.apiUrl}/kpis`);
  }
}