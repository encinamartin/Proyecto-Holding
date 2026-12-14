// Trae las herramientas para hacer pedidos por red, manejar respuestas y usar la estructura de área de mercado.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AreaMercado } from '../models/area-mercado.model';
import { API_CONFIG } from '../utils/api.config';

// Hace que este servicio esté disponible en toda la aplicación para quien lo necesite.
@Injectable({
  providedIn: 'root'
})
export class AreaMercadoService {
  // Prepara el cliente para hablar con el servidor y arma la ruta de áreas desde la configuración central.
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_CONFIG.baseUrl}/areas`;

  // Pide al servidor la lista completa de áreas de mercado guardadas.
  listarTodas(): Observable<AreaMercado[]> {
    return this.http.get<AreaMercado[]>(this.apiUrl);
  }

  // Pide al servidor los datos de un área de mercado específica según su número identificador.
  buscarPorId(id: number): Observable<AreaMercado> {
    return this.http.get<AreaMercado>(`${this.apiUrl}/${id}`);
  }

  // Envía al servidor los datos de una nueva área de mercado para que la guarde.
  crear(area: AreaMercado): Observable<AreaMercado> {
    return this.http.post<AreaMercado>(this.apiUrl, area);
  }

  // Envía los cambios de un área de mercado ya existente para actualizarla en el servidor.
  actualizar(id: number, area: AreaMercado): Observable<AreaMercado> {
    return this.http.put<AreaMercado>(`${this.apiUrl}/${id}`, area);
  }

  // Pide al servidor que borre el área de mercado indicada por su número identificador.
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}