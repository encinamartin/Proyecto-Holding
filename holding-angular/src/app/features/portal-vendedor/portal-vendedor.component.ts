// Trae las herramientas de Angular, RxJS y los módulos necesarios para el portal del vendedor.
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, of, switchMap } from 'rxjs';
// Importa el modelo de vendedor, los servicios de autenticación/vendedores y la utilidad de errores.
import { Vendedor } from '../../core/models/vendedor.model';
import { AuthService } from '../../core/services/auth.service';
import { VendedorService } from '../../core/services/vendedor.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente del portal del vendedor con su ficha de perfil y tabla de vendedores captados.
@Component({
  selector: 'app-portal-vendedor',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="portal-contenedor">
      <!-- Tarjeta superior: muestra los datos de perfil del vendedor autenticado o un aviso si no hay datos. -->
      <div class="card-bloque">
        <div class="encabezado-bloque">
          <h2>Ficha del Vendedor</h2>
        </div>

        @if (mensajeError()) {
          <p class="alerta-error">{{ mensajeError() }}</p>
        }

        @if (vendedor(); as v) {
          <div class="ficha-grid">
            <div class="ficha-item">
              <span class="ficha-label">Código de Vendedor</span>
              <span class="ficha-valor">{{ v.codigoVendedor }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Nombre Completo</span>
              <span class="ficha-valor">{{ v.nombre }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Dirección</span>
              <span class="ficha-valor">{{ v.direccion }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Empresa Asignada</span>
              <span class="ficha-valor">{{ v.empresa.nombre }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Captado Por</span>
              <span class="ficha-valor">{{ v.reclutador?.nombre ?? 'Ninguno (Vendedor Raíz)' }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Fecha de Captación</span>
              <span class="ficha-valor">{{ v.fechaCaptacion || 'N/A' }}</span>
            </div>
          </div>
        } @else if (!cargando()) {
          <p class="estado-vacio">No se encontraron datos de perfil para este vendedor.</p>
        }
      </div>

      <!-- Tarjeta inferior: lista los vendedores captados por el vendedor autenticado. -->
      <div class="card-bloque">
        <h2>Vendedores Captados</h2>
        <div class="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Nombre</th>
                <th>Usuario</th>
                <th>Dirección</th>
                <th>Empresa</th>
                <th>Fecha Captación</th>
              </tr>
            </thead>
            <tbody>
              @for (captado of captados(); track captado.idUsuario) {
                <tr>
                  <td>{{ captado.codigoVendedor }}</td>
                  <td>{{ captado.nombre }}</td>
                  <td>{{ captado.username }}</td>
                  <td>{{ captado.direccion }}</td>
                  <td>{{ captado.empresa.nombre }}</td>
                  <td>{{ captado.fechaCaptacion || 'N/A' }}</td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="6" class="estado-vacio">
                    {{ cargando() ? 'Cargando información...' : 'No tenés vendedores captados.' }}
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </section>
  `,
  styleUrl: './portal-vendedor.component.css'
})
export class PortalVendedorComponent implements OnInit {
  // Inyecta el servicio de autenticación y el servicio de vendedores.
  private readonly authService = inject(AuthService);
  private readonly vendedorService = inject(VendedorService);

  // Guarda en signals la ficha del vendedor, su red de captados, el estado de carga y los errores.
  readonly vendedor = signal<Vendedor | null>(null);
  readonly captados = signal<Vendedor[]>([]);
  readonly cargando = signal(false);
  readonly mensajeError = signal('');

  // Al iniciar el componente, dispara la carga del perfil y de los vendedores captados.
  ngOnInit(): void {
    this.cargarDatos();
  }

  // Busca el perfil del vendedor actual y luego consulta los vendedores captados por él.
  cargarDatos(): void {
    const sesion = this.authService.usuarioActual();
    if (!sesion) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');

    // Intenta buscar por ID; si falla, busca en el listado completo por ID o nombre de usuario.
    this.vendedorService
      .buscarPorId(sesion.idUsuario)
      .pipe(
        catchError(() =>
          this.vendedorService.listarTodos().pipe(
            switchMap((lista) => {
              const propio =
                lista.find((item) => item.idUsuario === sesion.idUsuario) ??
                lista.find((item) => item.username === sesion.username) ??
                null;
              return of(propio);
            })
          )
        ),
        // Guarda el perfil encontrado y pide los vendedores captados correspondientes.
        switchMap((perfil) => {
          this.vendedor.set(perfil);
          const idVendedor = perfil?.idUsuario ?? sesion.idUsuario;
          return this.vendedorService.listarCaptadosPor(idVendedor).pipe(
            catchError(() => of([] as Vendedor[]))
          );
        }),
        finalize(() => this.cargando.set(false))
      )
      .subscribe({
        next: (listaCaptados) => {
          this.captados.set(listaCaptados);
        },
        error: (err) => {
          this.mensajeError.set(
            extraerMensajeError(err, 'No se pudo cargar la información del vendedor.')
          );
        }
      });
  }
}