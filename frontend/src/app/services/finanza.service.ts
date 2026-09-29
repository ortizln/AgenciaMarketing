import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FinanzaResumen, CuentaPorCobrar } from '../models/gasto.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class FinanzaService {
  private apiUrl = `${environment.apiUrl}/finanzas`;

  constructor(private http: HttpClient) {}

  resumenProyecto(proyectoId: number): Observable<FinanzaResumen> {
    return this.http.get<FinanzaResumen>(`${this.apiUrl}/resumen/proyecto/${proyectoId}`);
  }

  cuentasPorCobrar(): Observable<CuentaPorCobrar[]> {
    return this.http.get<CuentaPorCobrar[]>(`${this.apiUrl}/cuentas-por-cobrar`);
  }
}