import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Pago, Abono } from '../models/pago.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PagoService {
  private apiUrl = `${environment.apiUrl}/pagos`;

  constructor(private http: HttpClient) {}

  // ===== CONSULTAS GENERALES =====
  getAll(): Observable<Pago[]> {
    return this.http.get<Pago[]>(this.apiUrl);
  }

  getById(id: number): Observable<Pago> {
    return this.http.get<Pago>(`${this.apiUrl}/${id}`);
  }

  // ===== COBROS A CLIENTES =====
  crearCobroACliente(pago: Pago): Observable<Pago> {
    return this.http.post<Pago>(`${this.apiUrl}/cobro-cliente`, pago);
  }

  getCobrosAClientes(): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/cobros-clientes`);
  }

  // ===== PAGOS A EMPLEADOS =====
  crearPagoAEmpleado(pago: Pago): Observable<Pago> {
    return this.http.post<Pago>(`${this.apiUrl}/pago-empleado`, pago);
  }

  getPagosAEmpleados(): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/pagos-empleados`);
  }

  getPagosByEmpleado(empleadoId: number): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/empleado/${empleadoId}`);
  }

  // ===== ANTICIPOS =====
  crearAnticipoAEmpleado(pago: Pago): Observable<Pago> {
    return this.http.post<Pago>(`${this.apiUrl}/anticipo-empleado`, pago);
  }

  getAnticipos(): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/anticipos`);
  }

  // ===== ABONOS =====
  registrarAbono(pagoId: number, abono: Abono): Observable<Pago> {
    return this.http.post<Pago>(`${this.apiUrl}/${pagoId}/abonos`, abono);
  }

  // ===== FILTRAR POR PROYECTO =====
  getPagosByProyecto(proyectoId: number): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/proyecto/${proyectoId}`);
  }

  // ===== FILTRAR POR ESTADO =====
  getPagosByEstado(estado: string): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${this.apiUrl}/estado/${estado}`);
  }

  // ===== ELIMINAR =====
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
