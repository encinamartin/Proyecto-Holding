// Importa las herramientas de Angular para componentes standalone, signals computados, inyección y ruteo.
import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
// Importa el servicio de autenticación para consultar el usuario actual, su rol y cerrar sesión.
import { AuthService } from './core/services/auth.service';

// Define la estructura de cada enlace que se muestra en la barra de pestañas.
interface PestanaNavegacion {
  etiqueta: string;
  ruta: string;
}

// Configura el componente raíz de la aplicación con su plantilla y hoja de estilos asociadas.
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  // Inyecta el router para navegar y el servicio de autenticación para leer sesión y permisos.
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  // Expone la señal con los datos del usuario autenticado actualmente.
  readonly usuarioActual = this.authService.usuarioActual;

  // Calcula el título del panel superior según el rol del usuario activo.
  readonly tituloPanel = computed(() => {
    if (this.authService.esVendedor()) {
      return 'Holding Empresarial - Portal Vendedor';
    }
    if (this.authService.esAsesor()) {
      return 'Holding Empresarial - Portal Asesor';
    }
    return 'Holding Empresarial - Panel Administrador';
  });

  // Determina las pestañas de navegación disponibles según si el usuario es vendedor, asesor o admin.
  readonly pestanas = computed<PestanaNavegacion[]>(() => {
    if (this.authService.esVendedor()) {
      return [{ etiqueta: 'Mi Perfil Comercial', ruta: '/mi-perfil-vendedor' }];
    }
    if (this.authService.esAsesor()) {
      return [{ etiqueta: 'Mi Perfil y Asignaciones', ruta: '/mi-perfil-asesor' }];
    }
    return [
      { etiqueta: 'Países', ruta: '/paises' },
      { etiqueta: 'Áreas de Mercado', ruta: '/areas-mercado' },
      { etiqueta: 'Empresas del Holding', ruta: '/empresas' },
      { etiqueta: 'Vendedores', ruta: '/vendedores' },
      { etiqueta: 'Asesores y Asignaciones', ruta: '/asesores' }
    ];
  });

  // Cierra la sesión actual y redirige al usuario a la pantalla de login.
  cerrarSesion(): void {
    this.authService.logout();
    void this.router.navigate(['/login']);
  }
}