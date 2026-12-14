// Trae las herramientas para hacer pedidos por red, guardar estado reactivo y usar los tipos de sesión.
import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginRequest, LoginResponse } from '../models/auth.model';
import { API_CONFIG } from '../utils/api.config';

// Hace que el servicio de sesión esté disponible en toda la aplicación.
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  // Prepara el cliente HTTP, la ruta de autenticación y la clave usada para recordar la sesión.
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${API_CONFIG.baseUrl}/auth`;
  private readonly storageKey = 'holding_usuario_sesion';

  // Guarda en memoria reactiva los datos del usuario que tiene sesión iniciada.
  private readonly sesionSignal = signal<LoginResponse | null>(this.leerSesionInicial());

  // Expone los datos del usuario actual y avisa si hay sesión iniciada.
  readonly usuarioActual = this.sesionSignal.asReadonly();
  readonly estaAutenticado = computed(() => this.sesionSignal() !== null);

  // Calcula el rol actual y helpers rápidos para saber si es admin, vendedor o asesor.
  readonly rol = computed(() => (this.sesionSignal()?.rol ?? '').toUpperCase());
  readonly esAdmin = computed(() => this.rol() === 'ADMIN');
  readonly esVendedor = computed(() => this.rol() === 'VENDEDOR');
  readonly esAsesor = computed(() => this.rol() === 'ASESOR');

  // Envía las credenciales al servidor y, si entran bien, guarda la sesión del usuario.
  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, request).pipe(
      tap((sesion) => this.guardarSesion(sesion))
    );
  }

  // Guarda los datos de sesión en el almacenamiento del navegador y actualiza la aplicación.
  guardarSesion(sesion: LoginResponse): void {
    localStorage.setItem(this.storageKey, JSON.stringify(sesion));
    this.sesionSignal.set(sesion);
  }

  // Devuelve los datos del usuario conectado en este momento o null si nadie entró.
  obtenerUsuarioActual(): LoginResponse | null {
    return this.sesionSignal();
  }

  // Borra la sesión guardada y limpia el usuario activo al cerrar sesión.
  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.sesionSignal.set(null);
  }

  // Elige qué pantalla inicial corresponde según el rol del usuario.
  rutaPorRol(rol?: string): string {
    const rolNormalizado = (rol ?? this.rol()).toUpperCase();
    if (rolNormalizado === 'VENDEDOR') {
      return '/mi-perfil-vendedor';
    }
    if (rolNormalizado === 'ASESOR') {
      return '/mi-perfil-asesor';
    }
    return '/paises';
  }

  // Recupera la sesión guardada al abrir la app y descarta datos dañados si no se pueden leer.
  private leerSesionInicial(): LoginResponse | null {
    const raw = localStorage.getItem(this.storageKey);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as LoginResponse;
    } catch {
      localStorage.removeItem(this.storageKey);
      return null;
    }
  }
}