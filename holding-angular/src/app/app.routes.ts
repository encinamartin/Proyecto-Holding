// Importa el tipo de rutas de Angular y el guard encargado de validar sesión y roles.
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

// Define las rutas de la aplicación con carga diferida por componente y control de acceso por rol.
export const routes: Routes = [
  // Redirige la raíz vacía hacia la vista inicial de países.
  {
    path: '',
    redirectTo: 'paises',
    pathMatch: 'full'
  },
  // Ruta pública para iniciar sesión en el sistema.
  {
    path: 'login',
    loadComponent: () =>
      import('./features/login/login.component').then((m) => m.LoginComponent)
  },
  // Rutas exclusivas del rol ADMIN para gestionar catálogos, empresas, vendedores y asesores.
  {
    path: 'paises',
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
    loadComponent: () =>
      import('./features/paises/paises.component').then((m) => m.PaisesComponent)
  },
  {
    path: 'areas-mercado',
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
    loadComponent: () =>
      import('./features/areas-mercado/areas-mercado.component').then((m) => m.AreasMercadoComponent)
  },
  {
    path: 'empresas',
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
    loadComponent: () =>
      import('./features/empresas/empresas.component').then((m) => m.EmpresasComponent)
  },
  {
    path: 'vendedores',
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
    loadComponent: () =>
      import('./features/vendedores/vendedores.component').then((m) => m.VendedoresComponent)
  },
  {
    path: 'asesores',
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
    loadComponent: () =>
      import('./features/asesores/asesores.component').then((m) => m.AsesoresComponent)
  },
  // Rutas de portal específicas para los roles VENDEDOR y ASESOR.
  {
    path: 'mi-perfil-vendedor',
    canActivate: [authGuard],
    data: { roles: ['VENDEDOR'] },
    loadComponent: () =>
      import('./features/portal-vendedor/portal-vendedor.component').then(
        (m) => m.PortalVendedorComponent
      )
  },
  {
    path: 'mi-perfil-asesor',
    canActivate: [authGuard],
    data: { roles: ['ASESOR'] },
    loadComponent: () =>
      import('./features/portal-asesor/portal-asesor.component').then(
        (m) => m.PortalAsesorComponent
      )
  },
  // Redirige cualquier ruta no coincidente hacia el inicio de sesión.
  {
    path: '**',
    redirectTo: 'login'
  }
];