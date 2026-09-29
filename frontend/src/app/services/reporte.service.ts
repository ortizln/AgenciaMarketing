import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ReporteService {
  private apiUrl = `${environment.apiUrl}/reportes`;

  constructor(private http: HttpClient) {}

  getReporteFinanciero(params: { proyectoId?: number; desde?: string; hasta?: string; formato: string }): Observable<HttpResponse<string>> {
    let httpParams = new HttpParams().set('formato', params.formato);
    if (params.proyectoId) {
      httpParams = httpParams.set('proyectoId', params.proyectoId);
    }
    if (params.desde) {
      httpParams = httpParams.set('desde', params.desde);
    }
    if (params.hasta) {
      httpParams = httpParams.set('hasta', params.hasta);
    }
    return this.http.get(`${this.apiUrl}/financiero/export`, {
      params: httpParams,
      responseType: 'text',
      observe: 'response'
    });
  }

  getCuentasCobrar(formato: string = 'CSV'): Observable<HttpResponse<string>> {
    const params = new HttpParams().set('formato', formato);
    return this.http.get(`${this.apiUrl}/cuentas-cobrar/export`, {
      params,
      responseType: 'text',
      observe: 'response'
    });
  }
}