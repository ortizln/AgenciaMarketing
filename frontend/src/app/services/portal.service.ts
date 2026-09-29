import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PortalResumen, PortalProyecto, PortalEntregable, PortalRevision, PortalPago, PortalCalendario } from '../models/portal.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PortalService {
  private apiUrl = `${environment.apiUrl}/portal`;

  constructor(private http: HttpClient) {}

  resumen(): Observable<PortalResumen> {
    return this.http.get<PortalResumen>(`${this.apiUrl}/resumen`);
  }

  proyectos(): Observable<PortalProyecto[]> {
    return this.http.get<PortalProyecto[]>(`${this.apiUrl}/proyectos`);
  }

  entregables(proyectoId?: number): Observable<PortalEntregable[]> {
    let params = new HttpParams();
    if (proyectoId) params = params.set('proyectoId', proyectoId.toString());
    return this.http.get<PortalEntregable[]>(`${this.apiUrl}/entregables`, { params });
  }

  revisionesPendientes(): Observable<PortalRevision[]> {
    return this.http.get<PortalRevision[]>(`${this.apiUrl}/revisiones-pendientes`);
  }

  pagos(): Observable<PortalPago[]> {
    return this.http.get<PortalPago[]>(`${this.apiUrl}/pagos`);
  }

  calendario(): Observable<PortalCalendario[]> {
    return this.http.get<PortalCalendario[]>(`${this.apiUrl}/calendario`);
  }

  aprobarEntregable(id: number): Observable<PortalRevision> {
    return this.http.post<PortalRevision>(`${this.apiUrl}/entregables/${id}/aprobar`, {});
  }

  solicitarCambios(id: number, comentario: string): Observable<PortalRevision> {
    return this.http.post<PortalRevision>(`${this.apiUrl}/entregables/${id}/solicitar-cambios`, { comentario });
  }
}