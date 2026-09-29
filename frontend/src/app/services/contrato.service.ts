import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Contrato, ContratoRequest } from '../models/contrato.model';

@Injectable({
  providedIn: 'root'
})
export class ContratoService {
  private readonly apiUrl = environment.apiUrl + '/api/contratos';

  constructor(private http: HttpClient) { }

  listar(estado?: string, proyectoId?: number, clienteId?: number): Observable<Contrato[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    if (proyectoId) params = params.set('proyectoId', proyectoId.toString());
    if (clienteId) params = params.set('clienteId', clienteId.toString());
    return this.http.get<Contrato[]>(this.apiUrl, { params });
  }

  getById(id: number): Observable<Contrato> {
    return this.http.get<Contrato>(`${this.apiUrl}/${id}`);
  }

  crear(dto: ContratoRequest | any): Observable<Contrato> {
    return this.http.post<Contrato>(this.apiUrl, dto);
  }

  actualizar(id: number, dto: any): Observable<Contrato> {
    return this.http.put<Contrato>(`${this.apiUrl}/${id}`, dto);
  }

  activar(id: number): Observable<Contrato> {
    return this.http.post<Contrato>(`${this.apiUrl}/${id}/activar`, {});
  }

  completar(id: number): Observable<Contrato> {
    return this.http.post<Contrato>(`${this.apiUrl}/${id}/completar`, {});
  }

  firmar(id: number, fechaFirma?: string): Observable<Contrato> {
    let params = new HttpParams();
    if (fechaFirma) params = params.set('fechaFirma', fechaFirma);
    return this.http.post<Contrato>(`${this.apiUrl}/${id}/firmar`, {}, { params });
  }

  cancelar(id: number): Observable<Contrato> {
    return this.http.post<Contrato>(`${this.apiUrl}/${id}/cancelar`, {});
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}