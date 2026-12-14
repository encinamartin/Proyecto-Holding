// Trae las herramientas para hacer pedidos por red, manejar respuestas y usar los tipos de asesor y asignación.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Asesor,
  AsesorRequest,
  AsignacionAsesor,
  AsignacionRequest
} from '../models/asesor.model';
import { API_CONFIG } from '../utils/api.config';

// Hace que este servicio esté disponible en toda la aplicación para quien lo necesite.
@Injectable({
  providedIn: 'root'
})
export class AsesorService {
  // Prepara el cliente para hablar con el servidor y guarda la dirección donde viven los asesores.
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_CONFIG.baseUrl}/asesores`;

  // Pide al servidor la lista completa de asesores registrados.
  listarTodos(): Observable<Asesor[]> {
    return this.http.get<Asesor[]>(this.apiUrl);
  }

  // Pide al servidor los datos de un asesor específico según su número identificador.
  buscarPorId(id: number): Observable<Asesor> {
    return this.http.get<Asesor>(`${this.apiUrl}/${id}`);
  }

  // Envía al servidor los datos de un nuevo asesor para darlo de alta.
  crear(request: AsesorRequest): Observable<Asesor> {
    return this.http.post<Asesor>(this.apiUrl, request);
  }

  // Envía los cambios de un asesor existente para actualizar su información en el servidor.
  actualizar(id: number, request: AsesorRequest): Observable<Asesor> {
    return this.http.put<Asesor>(`${this.apiUrl}/${id}`, request);
  }

  // Pide al servidor que elimine el asesor indicado por su número identificador.
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Pide al servidor todas las asignaciones de asesores a empresas y áreas de mercado.
  listarTodasLasAsignaciones(): Observable<AsignacionAsesor[]> {
    return this.http.get<AsignacionAsesor[]>(`${this.apiUrl}/asignaciones`);
  }

  // Consulta las empresas y áreas de mercado asignadas a un asesor en particular.
  listarAsignacionesPorAsesor(id: number): Observable<AsignacionAsesor[]> {
    return this.http.get<AsignacionAsesor[]>(`${this.apiUrl}/${id}/asignaciones`);
  }

  // Envía al servidor los datos para asignar un asesor a una empresa y un área desde una fecha.
  asignarAsesor(request: AsignacionRequest): Observable<AsignacionAsesor> {
    return this.http.post<AsignacionAsesor>(`${this.apiUrl}/asignaciones`, request);
  }

  // Pide al servidor que quite una asignación existente según su número identificador.
  eliminarAsignacion(idAsignacion: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/asignaciones/${idAsignacion}`);
  }
}