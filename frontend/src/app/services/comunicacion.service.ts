import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Comunicacion } from '../models/comunicacion.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ComunicacionService {
  private apiUrl = `${environment.apiUrl}/comunicaciones`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Comunicacion[]> {
    return this.http.get<Comunicacion[]>(this.apiUrl);
  }

  create(comunicacion: Comunicacion): Observable<Comunicacion> {
    return this.http.post<Comunicacion>(this.apiUrl, comunicacion);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getByTarea(tareaId: number): Observable<Comunicacion[]> {
    return this.http.get<Comunicacion[]>(`${this.apiUrl}/tarea/${tareaId}`);
  }

  getByProyecto(proyectoId: number): Observable<Comunicacion[]> {
    return this.http.get<Comunicacion[]>(`${this.apiUrl}/proyecto/${proyectoId}`);
  }
}
