// Trae las herramientas de Angular, RxJS y los módulos necesarios para el portal del asesor.
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, of, switchMap } from 'rxjs';
// Importa los modelos, servicios de autenticación/asesores y la utilidad para leer errores.
import { Asesor, AsignacionAsesor } from '../../core/models/asesor.model';
import { AsesorService } from '../../core/services/asesor.service';
import { AuthService } from '../../core/services/auth.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente del portal del asesor con su ficha profesional y tabla de asignaciones.
@Component({
  selector: 'app-portal-asesor',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="portal-contenedor">
      <!-- Tarjeta superior: muestra los datos de perfil del asesor autenticado o un aviso si no hay datos. -->
      <div class="card-bloque">
        <div class="encabezado-bloque">
          <h2>Perfil Profesional del Asesor</h2>
        </div>

        @if (mensajeError()) {
          <p class="alerta-error">{{ mensajeError() }}</p>
        }

        @if (asesor(); as a) {
          <div class="ficha-grid">
            <div class="ficha-item">
              <span class="ficha-label">Código Asesor</span>
              <span class="ficha-valor">{{ a.codigoAsesor }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Nombre Completo</span>
              <span class="ficha-valor">{{ a.nombre }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Titulación / Especialidad</span>
              <span class="ficha-valor">{{ a.titulacion }}</span>
            </div>
            <div class="ficha-item">
              <span class="ficha-label">Dirección</span>
              <span class="ficha-valor">{{ a.direccion }}</span>
            </div>
          </div>
        } @else if (!cargando()) {
          <p class="estado-vacio">No se encontraron datos de perfil para este asesor.</p>
        }
      </div>

      <!-- Tarjeta inferior: lista las empresas y áreas de mercado asignadas al asesor. -->
      <div class="card-bloque">
        <h2>Empresas y Áreas de Mercado Asesoradas</h2>
        <div class="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>ID Asignación</th>
                <th>Empresa Asesorada</th>
                <th>Área de Mercado</th>
                <th>Fecha de Inicio</th>
              </tr>
            </thead>
            <tbody>
              @for (asignacion of asignaciones(); track asignacion.idAsignacion) {
                <tr>
                  <td>{{ asignacion.idAsignacion }}</td>
                  <td>{{ asignacion.empresa.nombre }}</td>
                  <td>{{ asignacion.areaMercado.nombre }}</td>
                  <td>{{ asignacion.fechaInicio }}</td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="4" class="estado-vacio">
                    {{ cargando() ? 'Cargando asignaciones...' : 'No tenés asignaciones registradas.' }}
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </section>
  `,
  styleUrl: './portal-asesor.component.css'
})
export class PortalAsesorComponent implements OnInit {
  // Inyecta el servicio de autenticación y el servicio de asesores.
  private readonly authService = inject(AuthService);
  private readonly asesorService = inject(AsesorService);

  // Guarda en signals el perfil del asesor, sus asignaciones, el estado de carga y el mensaje de error.
  readonly asesor = signal<Asesor | null>(null);
  readonly asignaciones = signal<AsignacionAsesor[]>([]);
  readonly cargando = signal(false);
  readonly mensajeError = signal('');

  // Al iniciar la vista, dispara la carga del perfil y de las asignaciones del usuario logueado.
  ngOnInit(): void {
    this.cargarDatos();
  }

  // Busca el perfil del asesor actual y, a continuación, consulta sus asignaciones vigentes.
  cargarDatos(): void {
    const sesion = this.authService.usuarioActual();
    if (!sesion) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');

    // Intenta buscar por ID; si falla, busca en el listado completo por ID o nombre de usuario.
    this.asesorService
      .buscarPorId(sesion.idUsuario)
      .pipe(
        catchError(() =>
          this.asesorService.listarTodos().pipe(
            switchMap((lista) => {
              const propio =
                lista.find((item) => item.idUsuario === sesion.idUsuario) ??
                lista.find((item) => item.username === sesion.username) ??
                null;
              return of(propio);
            })
          )
        ),
        // Guarda el perfil encontrado y pide las asignaciones correspondientes al asesor.
        switchMap((perfil) => {
          this.asesor.set(perfil);
          const idAsesor = perfil?.idUsuario ?? sesion.idUsuario;
          return this.asesorService.listarAsignacionesPorAsesor(idAsesor).pipe(
            catchError(() => of([] as AsignacionAsesor[]))
          );
        }),
        finalize(() => this.cargando.set(false))
      )
      .subscribe({
        next: (listaAsignaciones) => {
          this.asignaciones.set(listaAsignaciones);
        },
        error: (err) => {
          this.mensajeError.set(
            extraerMensajeError(err, 'No se pudo cargar la información del asesor.')
          );
        }
      });
  }
}