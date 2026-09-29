import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CalendarioPublicacion, CalendarioPublicacionRequest, CalendarioEstadoCount, PiezaContenido, RevisionContenido } from '../models/calendario-publicacion.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CalendarioService {
  private apiUrl = `${environment.apiUrl}/calendario`;

  constructor(private http: HttpClient) {}

  listar(params?: { proyectoId?: number; desde?: string; hasta?: string; estado?: string }): Observable<CalendarioPublicacion[]> {
    let httpParams = new HttpParams();
    if (params?.proyectoId) httpParams = httpParams.set('proyectoId', params.proyectoId.toString());
    if (params?.desde) httpParams = httpParams.set('desde', params.desde);
    if (params?.hasta) httpParams = httpParams.set('hasta', params.hasta);
    if (params?.estado) httpParams = httpParams.set('estado', params.estado);
    return this.http.get<CalendarioPublicacion[]>(this.apiUrl, { params: httpParams });
  }

  getEstados(): Observable<CalendarioEstadoCount> {
    return this.http.get<CalendarioEstadoCount>(`${this.apiUrl}/estados`);
  }

  getById(id: number): Observable<CalendarioPublicacion> {
    return this.http.get<CalendarioPublicacion>(`${this.apiUrl}/${id}`);
  }

  crear(req: CalendarioPublicacionRequest): Observable<CalendarioPublicacion> {
    return this.http.post<CalendarioPublicacion>(this.apiUrl, req);
  }

  actualizar(id: number, req: CalendarioPublicacionRequest): Observable<CalendarioPublicacion> {
    return this.http.put<CalendarioPublicacion>(`${this.apiUrl}/${id}`, req);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  publicar(id: number): Observable<CalendarioPublicacion> {
    return this.http.post<CalendarioPublicacion>(`${this.apiUrl}/${id}/publicar`, {});
  }

  cancelar(id: number): Observable<CalendarioPublicacion> {
    return this.http.post<CalendarioPublicacion>(`${this.apiUrl}/${id}/cancelar`, {});
  }

  listarPiezas(publicacionId: number): Observable<PiezaContenido[]> {
    return this.http.get<PiezaContenido[]>(`${this.apiUrl}/piezas/publicacion/${publicacionId}`);
  }

  subirPieza(publicacionId: number, archivo: File, descripcion?: string): Observable<PiezaContenido> {
    const formData = new FormData();
    formData.append('publicacionId', publicacionId.toString());
    formData.append('archivo', archivo);
    if (descripcion) formData.append('descripcion', descripcion);
    return this.http.post<PiezaContenido>(`${this.apiUrl}/piezas`, formData);
  }

  eliminarPieza(piezaId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/piezas/${piezaId}`);
  }

  listarRevisiones(piezaId: number): Observable<RevisionContenido[]> {
    return this.http.get<RevisionContenido[]>(`${this.apiUrl}/revisiones/pieza/${piezaId}`);
  }

  crearRevision(piezaId: number, estado: string, comentario?: string): Observable<RevisionContenido> {
    return this.http.post<RevisionContenido>(`${this.apiUrl}/revisiones`, {
      piezaId,
      estado,
      comentario: comentario ?? ''
    });
  }
}