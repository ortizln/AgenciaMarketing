import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProyectoServicio } from '../models/proyecto-servicio.model';
import { Proyecto } from '../models/proyecto.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ProyectoServicioService {
  private apiUrl = `${environment.apiUrl}/proyectos`;

  constructor(private http: HttpClient) {}

  getByProyecto(proyectoId: number): Observable<ProyectoServicio[]> {
    return this.http.get<ProyectoServicio[]>(`${this.apiUrl}/${proyectoId}/servicios`);
  }

  asignar(proyectoId: number, item: ProyectoServicio): Observable<ProyectoServicio> {
    return this.http.post<ProyectoServicio>(`${this.apiUrl}/${proyectoId}/servicios`, item);
  }

  update(proyectoId: number, id: number, item: ProyectoServicio): Observable<ProyectoServicio> {
    return this.http.put<ProyectoServicio>(`${this.apiUrl}/${proyectoId}/servicios/${id}`, item);
  }

  quitar(proyectoId: number, id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${proyectoId}/servicios/${id}`);
  }

  getRentabilidad(proyectoId: number): Observable<Proyecto> {
    return this.http.get<Proyecto>(`${this.apiUrl}/${proyectoId}/servicios/rentabilidad`);
  }
}