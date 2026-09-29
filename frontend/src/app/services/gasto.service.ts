import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Gasto, GastoRequest } from '../models/gasto.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class GastoService {
  private apiUrl = `${environment.apiUrl}/gastos`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Gasto[]> {
    return this.http.get<Gasto[]>(this.apiUrl);
  }

  getByProyecto(proyectoId: number): Observable<Gasto[]> {
    return this.http.get<Gasto[]>(`${this.apiUrl}/proyecto/${proyectoId}`);
  }

  getByCategoria(categoria: string): Observable<Gasto[]> {
    return this.http.get<Gasto[]>(`${this.apiUrl}/categoria/${categoria}`);
  }

  getByFecha(desde: string, hasta: string): Observable<Gasto[]> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<Gasto[]>(`${this.apiUrl}/fecha`, { params });
  }

  create(gasto: GastoRequest): Observable<Gasto> {
    return this.http.post<Gasto>(this.apiUrl, gasto);
  }

  update(id: number, gasto: GastoRequest): Observable<Gasto> {
    return this.http.put<Gasto>(`${this.apiUrl}/${id}`, gasto);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}