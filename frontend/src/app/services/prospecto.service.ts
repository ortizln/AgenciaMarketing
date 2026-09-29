import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Prospecto, ProspectoKpis } from '../models/prospecto.model';

@Injectable({
  providedIn: 'root'
})
export class ProspectoService {
  private readonly apiUrl = environment.apiUrl + '/api/prospectos';

  constructor(private http: HttpClient) { }

  listar(estado?: string, asignadoAId?: number): Observable<Prospecto[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    if (asignadoAId) params = params.set('asignadoAId', asignadoAId.toString());
    return this.http.get<Prospecto[]>(this.apiUrl, { params });
  }

  getById(id: number): Observable<Prospecto> {
    return this.http.get<Prospecto>(`${this.apiUrl}/${id}`);
  }

  crear(dto: any): Observable<Prospecto> {
    return this.http.post<Prospecto>(this.apiUrl, dto);
  }

  actualizar(id: number, dto: any): Observable<Prospecto> {
    return this.http.put<Prospecto>(`${this.apiUrl}/${id}`, dto);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  kpis(): Observable<ProspectoKpis> {
    return this.http.get<ProspectoKpis>(`${this.apiUrl}/kpis`);
  }

  checkConvertible(prospectoId: number): Observable<any> {
    const params = new HttpParams().set('prospectoId', prospectoId.toString());
    return this.http.get<any>(`${this.apiUrl}/convertir-a-cotizacion/check`, { params });
  }
}