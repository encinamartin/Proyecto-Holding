// Trae las herramientas para hacer pedidos por red, manejar respuestas y usar los tipos de empresa.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Empresa, EmpresaRequest } from '../models/empresa.model';
import { API_CONFIG } from '../utils/api.config';

// Hace que este servicio esté disponible en toda la aplicación para quien lo necesite.
@Injectable({
  providedIn: 'root'
})
export class EmpresaService {
  // Prepara el cliente para hablar con el servidor y guarda la dirección donde viven las empresas.
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_CONFIG.baseUrl}/empresas`;

  // Pide al servidor la lista completa de empresas registradas.
  listarTodas(): Observable<Empresa[]> {
    return this.http.get<Empresa[]>(this.apiUrl);
  }

  // Pide al servidor los datos de una empresa específica según su número identificador.
  buscarPorId(id: number): Observable<Empresa> {
    return this.http.get<Empresa>(`${this.apiUrl}/${id}`);
  }

  // Envía al servidor los datos de una nueva empresa para que la guarde.
  crear(request: EmpresaRequest): Observable<Empresa> {
    return this.http.post<Empresa>(this.apiUrl, request);
  }

  // Envía los cambios de una empresa ya existente para actualizarla en el servidor.
  actualizar(id: number, request: EmpresaRequest): Observable<Empresa> {
    return this.http.put<Empresa>(`${this.apiUrl}/${id}`, request);
  }

  // Pide al servidor que borre la empresa indicada por su número identificador.
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}