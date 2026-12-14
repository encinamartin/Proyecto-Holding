// Trae las herramientas para hacer pedidos por red, manejar respuestas y usar los tipos de vendedor.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Vendedor, VendedorRequest } from '../models/vendedor.model';
import { API_CONFIG } from '../utils/api.config';

// Hace que este servicio esté disponible en toda la aplicación para quien lo necesite.
@Injectable({
  providedIn: 'root'
})
export class VendedorService {
  // Prepara el cliente para hablar con el servidor y guarda la dirección donde viven los vendedores.
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_CONFIG.baseUrl}/vendedores`;

  // Pide al servidor la lista completa de vendedores registrados.
  listarTodos(): Observable<Vendedor[]> {
    return this.http.get<Vendedor[]>(this.apiUrl);
  }

  // Pide al servidor los datos de un vendedor específico según su número identificador.
  buscarPorId(id: number): Observable<Vendedor> {
    return this.http.get<Vendedor>(`${this.apiUrl}/${id}`);
  }

  // Consulta los vendedores que fueron captados por el vendedor indicado.
  listarCaptadosPor(id: number): Observable<Vendedor[]> {
    return this.http.get<Vendedor[]>(`${this.apiUrl}/${id}/captados`);
  }

  // Envía al servidor los datos de un nuevo vendedor para darlo de alta.
  crear(request: VendedorRequest): Observable<Vendedor> {
    return this.http.post<Vendedor>(this.apiUrl, request);
  }

  // Envía los cambios de un vendedor existente para actualizar sus datos o su posición en la red.
  actualizar(id: number, request: VendedorRequest): Observable<Vendedor> {
    return this.http.put<Vendedor>(`${this.apiUrl}/${id}`, request);
  }

  // Pide al servidor que borre el vendedor indicado por su número identificador.
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}