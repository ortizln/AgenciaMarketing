import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TareaDependencia } from '../models/tarea-dependencia.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class TareaDependenciaService {
  private apiUrl = `${environment.apiUrl}/tareas-dependencias`;

  constructor(private http: HttpClient) {}

  getDeTarea(tareaId: number): Observable<TareaDependencia[]> {
    return this.http.get<TareaDependencia[]>(`${this.apiUrl}/tarea/${tareaId}`);
  }

  getDependientes(tareaId: number): Observable<TareaDependencia[]> {
    return this.http.get<TareaDependencia[]>(`${this.apiUrl}/dependiente/${tareaId}`);
  }

  agregar(tareaId: number, tareaDependienteId: number): Observable<TareaDependencia> {
    return this.http.post<TareaDependencia>(this.apiUrl, { tareaId, tareaDependienteId });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}