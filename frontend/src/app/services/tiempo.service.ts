import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RegistroTiempo } from '../models/registro-tiempo.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class TiempoService {
  private apiUrl = `${environment.apiUrl}/tiempo`;

  constructor(private http: HttpClient) {}

  iniciar(tareaId: number): Observable<RegistroTiempo> {
    return this.http.post<RegistroTiempo>(`${this.apiUrl}/iniciar`, { tareaId });
  }

  finalizar(registroId: number): Observable<RegistroTiempo> {
    return this.http.post<RegistroTiempo>(`${this.apiUrl}/finalizar/${registroId}`, null);
  }

  cancelar(registroId: number): Observable<RegistroTiempo> {
    return this.http.post<RegistroTiempo>(`${this.apiUrl}/cancelar/${registroId}`, null);
  }

  getActivo(): Observable<RegistroTiempo> {
    return this.http.get<RegistroTiempo>(`${this.apiUrl}/activo`);
  }

  getPorUsuario(usuarioId: number): Observable<RegistroTiempo[]> {
    return this.http.get<RegistroTiempo[]>(`${this.apiUrl}/usuario/${usuarioId}`);
  }

  getPorTarea(tareaId: number): Observable<RegistroTiempo[]> {
    return this.http.get<RegistroTiempo[]>(`${this.apiUrl}/tarea/${tareaId}`);
  }
}