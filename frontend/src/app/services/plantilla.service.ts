import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PlantillaProyecto } from '../models/plantilla.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PlantillaService {
  private apiUrl = `${environment.apiUrl}/plantillas`;

  constructor(private http: HttpClient) {}

  getAll(activos?: boolean): Observable<PlantillaProyecto[]> {
    const params = activos !== undefined ? new HttpParams().set('activos', activos) : undefined;
    return this.http.get<PlantillaProyecto[]>(this.apiUrl, { params });
  }

  getById(id: number): Observable<PlantillaProyecto> {
    return this.http.get<PlantillaProyecto>(`${this.apiUrl}/${id}`);
  }

  create(plantilla: PlantillaProyecto): Observable<PlantillaProyecto> {
    return this.http.post<PlantillaProyecto>(this.apiUrl, plantilla);
  }

  update(id: number, plantilla: PlantillaProyecto): Observable<PlantillaProyecto> {
    return this.http.put<PlantillaProyecto>(`${this.apiUrl}/${id}`, plantilla);
  }

  toggleActivo(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/${id}/toggle`, null);
  }
}