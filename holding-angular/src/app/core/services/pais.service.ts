// Trae las herramientas para hacer pedidos por red, manejar respuestas y usar el tipo de país.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Pais } from '../models/pais.model';
import { API_CONFIG } from '../utils/api.config';

// Hace que este servicio esté disponible en toda la aplicación para quien lo necesite.
@Injectable({
  providedIn: 'root'
})
export class PaisService {
  // Prepara el cliente para hablar con el servidor y arma la ruta de países desde la configuración central.
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_CONFIG.baseUrl}/paises`;

  // Pide al servidor la lista completa de países registrados.
  listarTodos(): Observable<Pais[]> {
    return this.http.get<Pais[]>(this.apiUrl);
  }

  // Pide al servidor los datos de un país específico según su número identificador.
  buscarPorId(id: number): Observable<Pais> {
    return this.http.get<Pais>(`${this.apiUrl}/${id}`);
  }

  // Envía al servidor los datos de un nuevo país para que lo guarde.
  crear(pais: Pais): Observable<Pais> {
    return this.http.post<Pais>(this.apiUrl, pais);
  }

  // Envía los cambios de un país ya existente para actualizarlo en el servidor.
  actualizar(id: number, pais: Pais): Observable<Pais> {
    return this.http.put<Pais>(`${this.apiUrl}/${id}`, pais);
  }

  // Pide al servidor que borre el país indicado por su número identificador.
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}