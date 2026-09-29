import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Entregable, RevisionAccion } from '../models/entregable.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class EntregableService {
  private apiUrl = `${environment.apiUrl}/entregables`;

  constructor(private http: HttpClient) {}

  getByTarea(tareaId: number): Observable<Entregable[]> {
    return this.http.get<Entregable[]>(`${this.apiUrl}/tarea/${tareaId}`);
  }

  getById(id: number): Observable<Entregable> {
    return this.http.get<Entregable>(`${this.apiUrl}/${id}`);
  }

  subir(tareaId: number, archivo: File, comentario?: string): Observable<Entregable> {
    const formData = new FormData();
    formData.append('tareaId', tareaId.toString());
    formData.append('archivo', archivo);
    if (comentario) formData.append('comentario', comentario);
    return this.http.post<Entregable>(this.apiUrl, formData);
  }

  agregarVersion(id: number, archivo: File, comentario?: string): Observable<Entregable> {
    const formData = new FormData();
    formData.append('archivo', archivo);
    if (comentario) formData.append('comentario', comentario);
    return this.http.post<Entregable>(`${this.apiUrl}/${id}/version`, formData);
  }

  revisar(id: number, accion: RevisionAccion, comentario?: string): Observable<Entregable> {
    return this.http.post<Entregable>(`${this.apiUrl}/${id}/revision`, { accionEnum: accion, comentario });
  }

  descargarUrl(id: number, version?: number): string {
    const params = version !== undefined ? `?version=${version}` : '';
    return `${this.apiUrl}/${id}/descargar${params}`;
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}