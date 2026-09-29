import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Cotizacion, CotizacionRequest } from '../models/cotizacion.model';
import { Contrato } from '../models/contrato.model';

@Injectable({
  providedIn: 'root'
})
export class CotizacionService {
  private readonly apiUrl = environment.apiUrl + '/api/cotizaciones';

  constructor(private http: HttpClient) { }

  listar(estado?: string, proyectoId?: number, clienteId?: number): Observable<Cotizacion[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    if (proyectoId) params = params.set('proyectoId', proyectoId.toString());
    if (clienteId) params = params.set('clienteId', clienteId.toString());
    return this.http.get<Cotizacion[]>(this.apiUrl, { params });
  }

  getById(id: number): Observable<Cotizacion> {
    return this.http.get<Cotizacion>(`${this.apiUrl}/${id}`);
  }

  crear(dto: CotizacionRequest | any): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(this.apiUrl, dto);
  }

  actualizar(id: number, dto: any): Observable<Cotizacion> {
    return this.http.put<Cotizacion>(`${this.apiUrl}/${id}`, dto);
  }

  marcarVencidas(): Observable<number> {
    return this.http.post<number>(`${this.apiUrl}/marcar-vencidas`, {});
  }

  enviar(id: number): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(`${this.apiUrl}/${id}/enviar`, {});
  }

  aceptar(id: number): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(`${this.apiUrl}/${id}/aceptar`, {});
  }

  rechazar(id: number): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(`${this.apiUrl}/${id}/rechazar`, {});
  }

  cancelar(id: number): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(`${this.apiUrl}/${id}/cancelar`, {});
  }

  duplicar(id: number): Observable<Cotizacion> {
    return this.http.post<Cotizacion>(`${this.apiUrl}/${id}/duplicar`, {});
  }

  convertirContrato(id: number): Observable<Contrato> {
    return this.http.post<Contrato>(`${this.apiUrl}/${id}/convertir-contrato`, {});
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}