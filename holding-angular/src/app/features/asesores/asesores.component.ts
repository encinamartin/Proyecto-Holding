// Trae las herramientas de Angular, formularios reactivos y RxJS para construir la vista de asesores.
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, finalize } from 'rxjs';
// Importa los modelos de asesores y entidades relacionadas.
import {
  Asesor,
  AsesorRequest,
  AsignacionAsesor,
  AsignacionRequest
} from '../../core/models/asesor.model';
import { AreaMercado } from '../../core/models/area-mercado.model';
import { Empresa } from '../../core/models/empresa.model';
// Importa los servicios de red y el ayudante para extraer mensajes de error.
import { AsesorService } from '../../core/services/asesor.service';
import { EmpresaService } from '../../core/services/empresa.service';
import { AreaMercadoService } from '../../core/services/area-mercado.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente de gestión de asesores y sus asignaciones a empresas y áreas de mercado.
@Component({
  selector: 'app-asesores',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="panel-seccion">
      <!-- Bloque superior: formulario, botones y tabla para administrar asesores. -->
      <div class="card-bloque">
        <h2>1. Gestión de Asesores del Holding</h2>

        <!-- Formulario para crear o editar los datos de un asesor. -->
        <form [formGroup]="asesorForm" (ngSubmit)="guardarAsesor()" class="grid-form">
          <div class="campo">
            <label for="codigoAsesor">Código Asesor:</label>
            <input
              id="codigoAsesor"
              type="text"
              formControlName="codigoAsesor"
              placeholder="Ej. 1"
            />
          </div>

          <div class="campo">
            <label for="nombre">Nombre Completo:</label>
            <input
              id="nombre"
              type="text"
              formControlName="nombre"
              placeholder="Ej. Mermoz Daniel"
            />
          </div>

          <div class="campo">
            <label for="titulacion">Titulación / Especialidad:</label>
            <input
              id="titulacion"
              type="text"
              formControlName="titulacion"
              placeholder="Ej. Licenciado en Ciberseguridad"
            />
          </div>

          <div class="campo">
            <label for="direccion">Dirección:</label>
            <input
              id="direccion"
              type="text"
              formControlName="direccion"
              placeholder="Ej. Triunvirato 3500"
            />
          </div>

          <div class="campo">
            <label for="username">Usuario (Login):</label>
            <input
              id="username"
              type="text"
              formControlName="username"
              placeholder="Ej. mermoz"
            />
          </div>

          <div class="campo">
            <label for="password">Contraseña:</label>
            <input
              id="password"
              type="password"
              formControlName="password"
              placeholder="Contraseña de acceso"
            />
          </div>
        </form>

        <!-- Acciones principales para guardar, eliminar, limpiar o refrescar todo. -->
        <div class="barra-acciones">
          <button type="button" (click)="guardarAsesor()" [disabled]="cargando()">
            Guardar / Actualizar Asesor
          </button>
          <button
            type="button"
            (click)="eliminarAsesorSeleccionado()"
            [disabled]="cargando() || idAsesorSeleccionado() === null"
          >
            Eliminar Asesor
          </button>
          <button type="button" (click)="limpiarFormularioAsesor()" [disabled]="cargando()">
            Limpiar
          </button>
          <button type="button" (click)="refrescarTodo()" [disabled]="cargando()">
            Refrescar Todo
          </button>
        </div>

        <!-- Mensajes de error o confirmación correspondientes a la gestión de asesores. -->
        @if (mensajeErrorAsesor()) {
          <p class="alerta error">{{ mensajeErrorAsesor() }}</p>
        }
        @if (mensajeExitoAsesor()) {
          <p class="alerta exito">{{ mensajeExitoAsesor() }}</p>
        }

        <!-- Tabla de asesores; hacer clic en una fila selecciona el asesor para editarlo o ver asignaciones. -->
        <div class="tabla-contenedor sub-tabla">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Código</th>
                <th>Nombre</th>
                <th>Titulación</th>
                <th>Usuario</th>
                <th>Dirección</th>
              </tr>
            </thead>
            <tbody>
              @for (asesor of asesores(); track asesor.idUsuario) {
                <tr
                  (click)="seleccionarAsesor(asesor)"
                  [class.fila-seleccionada]="asesor.idUsuario === idAsesorSeleccionado()"
                >
                  <td>{{ asesor.idUsuario }}</td>
                  <td>{{ asesor.codigoAsesor }}</td>
                  <td>{{ asesor.nombre }}</td>
                  <td>{{ asesor.titulacion }}</td>
                  <td>{{ asesor.username }}</td>
                  <td>{{ asesor.direccion }}</td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="6" class="estado-vacio">
                    {{ cargando() ? 'Cargando asesores...' : 'No hay asesores registrados.' }}
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>

      <!-- Bloque inferior: formulario y tabla de asignaciones del asesor seleccionado. -->
      <div class="card-bloque">
        <h2>
          2. Asignaciones del Asesor Seleccionado (Empresa + Área de Mercado)
          @if (asesorSeleccionado(); as seleccionado) {
            <span class="subtitulo-asesor">— {{ seleccionado.nombre }}</span>
          }
        </h2>

        <!-- Formulario para vincular al asesor elegido con una empresa y un área desde una fecha. -->
        <form [formGroup]="asignacionForm" (ngSubmit)="asignarEmpresaYArea()" class="grid-asignacion">
          <div class="campo">
            <label for="idEmpresa">Empresa:</label>
            <select id="idEmpresa" formControlName="idEmpresa">
              <option [ngValue]="null">-- Seleccionar Empresa --</option>
              @for (empresa of empresas(); track empresa.idEmpresa) {
                <option [ngValue]="empresa.idEmpresa">
                  {{ empresa.nombre }} (ID: {{ empresa.idEmpresa }})
                </option>
              }
            </select>
          </div>

          <div class="campo">
            <label for="idArea">Área de Mercado:</label>
            <select id="idArea" formControlName="idArea">
              <option [ngValue]="null">-- Seleccionar Área --</option>
              @for (area of areas(); track area.idArea ?? area.nombre) {
                <option [ngValue]="area.idArea ?? null">
                  {{ area.nombre }} (ID: {{ area.idArea }})
                </option>
              }
            </select>
          </div>

          <div class="campo">
            <label for="fechaInicio">Fecha Inicio:</label>
            <input id="fechaInicio" type="date" formControlName="fechaInicio" />
          </div>

          <div class="campo accion-alineada">
            <button
              type="submit"
              [disabled]="cargando() || idAsesorSeleccionado() === null"
            >
              Asignar Empresa y Área
            </button>
          </div>
        </form>

        <!-- Mensajes de error o confirmación correspondientes a las asignaciones. -->
        @if (mensajeErrorAsignacion()) {
          <p class="alerta error">{{ mensajeErrorAsignacion() }}</p>
        }
        @if (mensajeExitoAsignacion()) {
          <p class="alerta exito">{{ mensajeExitoAsignacion() }}</p>
        }

        <!-- Tabla con las asignaciones vigentes del asesor seleccionado. -->
        <div class="tabla-contenedor sub-tabla">
          <table>
            <thead>
              <tr>
                <th>ID Asignación</th>
                <th>Empresa</th>
                <th>Área de Mercado</th>
                <th>Fecha Inicio</th>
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
                    {{
                      idAsesorSeleccionado() === null
                        ? 'Seleccioná un asesor en la tabla superior para ver sus asignaciones.'
                        : 'El asesor seleccionado no tiene asignaciones registradas.'
                    }}
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </section>
  `,
  styleUrl: './asesores.component.css'
})
export class AsesoresComponent implements OnInit {
  // Inyecta los servicios de asesores, empresas y áreas de mercado, junto con el constructor de formularios.
  private readonly asesorService = inject(AsesorService);
  private readonly empresaService = inject(EmpresaService);
  private readonly areaMercadoService = inject(AreaMercadoService);
  private readonly fb = inject(FormBuilder);

  // Guarda en signals los listados, el asesor seleccionado, el estado de carga y los mensajes.
  readonly asesores = signal<Asesor[]>([]);
  readonly empresas = signal<Empresa[]>([]);
  readonly areas = signal<AreaMercado[]>([]);
  readonly asignaciones = signal<AsignacionAsesor[]>([]);
  readonly asesorSeleccionado = signal<Asesor | null>(null);
  readonly idAsesorSeleccionado = signal<number | null>(null);
  readonly cargando = signal(false);
  readonly mensajeErrorAsesor = signal('');
  readonly mensajeExitoAsesor = signal('');
  readonly mensajeErrorAsignacion = signal('');
  readonly mensajeExitoAsignacion = signal('');

  // Define los campos del formulario de asesor y sus reglas básicas de validación.
  readonly asesorForm = this.fb.group({
    codigoAsesor: ['', [Validators.required]],
    nombre: ['', [Validators.required]],
    titulacion: ['', [Validators.required]],
    direccion: ['', [Validators.required]],
    username: ['', [Validators.required]],
    password: ['']
  });

  // Define los campos del formulario de asignación con la fecha de hoy por defecto.
  readonly asignacionForm = this.fb.group({
    idEmpresa: [null as number | null, [Validators.required]],
    idArea: [null as number | null, [Validators.required]],
    fechaInicio: [this.fechaHoyIso(), [Validators.required]]
  });

  // Al iniciar la pantalla, carga asesores, empresas y áreas de mercado.
  ngOnInit(): void {
    this.refrescarTodo();
  }

  // Consulta en paralelo asesores, empresas y áreas, y actualiza las asignaciones si había alguien elegido.
  refrescarTodo(): void {
    this.cargando.set(true);
    this.mensajeErrorAsesor.set('');

    forkJoin({
      asesores: this.asesorService.listarTodos(),
      empresas: this.empresaService.listarTodas(),
      areas: this.areaMercadoService.listarTodas()
    })
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: ({ asesores, empresas, areas }) => {
          this.asesores.set(asesores);
          this.empresas.set(empresas);
          this.areas.set(areas);

          // Mantiene sincronizado el asesor seleccionado y recarga sus asignaciones si sigue existiendo.
          const idActual = this.idAsesorSeleccionado();
          if (idActual !== null) {
            const actualizado = asesores.find((a) => a.idUsuario === idActual) ?? null;
            this.asesorSeleccionado.set(actualizado);
            if (actualizado) {
              this.cargarAsignaciones(actualizado.idUsuario);
            } else {
              this.asignaciones.set([]);
            }
          }
        },
        error: (err) => {
          this.mensajeErrorAsesor.set(
            extraerMensajeError(err, 'No se pudieron cargar los datos de asesores.')
          );
        }
      });
  }

  // Selecciona un asesor, carga sus datos en el formulario y consulta sus asignaciones.
  seleccionarAsesor(asesor: Asesor): void {
    this.asesorSeleccionado.set(asesor);
    this.idAsesorSeleccionado.set(asesor.idUsuario);
    this.mensajeErrorAsesor.set('');
    this.mensajeExitoAsesor.set('');
    this.mensajeErrorAsignacion.set('');
    this.mensajeExitoAsignacion.set('');

    this.asesorForm.setValue({
      codigoAsesor: asesor.codigoAsesor,
      nombre: asesor.nombre,
      titulacion: asesor.titulacion,
      direccion: asesor.direccion,
      username: asesor.username,
      password: ''
    });

    this.cargarAsignaciones(asesor.idUsuario);
  }

  // Busca en el servidor las asignaciones de empresa y área correspondientes al asesor indicado.
  cargarAsignaciones(idAsesor: number): void {
    this.asesorService.listarAsignacionesPorAsesor(idAsesor).subscribe({
      next: (lista) => {
        this.asignaciones.set(lista);
      },
      error: (err) => {
        this.mensajeErrorAsignacion.set(
          extraerMensajeError(err, 'No se pudieron cargar las asignaciones del asesor.')
        );
      }
    });
  }

  // Valida los datos del asesor y crea uno nuevo o actualiza el seleccionado.
  guardarAsesor(): void {
    this.mensajeErrorAsesor.set('');
    this.mensajeExitoAsesor.set('');

    const raw = this.asesorForm.getRawValue();
    const idActual = this.idAsesorSeleccionado();
    const esCreacion = idActual === null;

    // Exige contraseña al crear un asesor nuevo; al editar, permite dejarla vacía si no se cambia.
    if (this.asesorForm.invalid || (esCreacion && !(raw.password ?? '').trim())) {
      this.asesorForm.markAllAsTouched();
      this.mensajeErrorAsesor.set(
        esCreacion
          ? 'Completá todos los campos del asesor, incluyendo la contraseña.'
          : 'Completá todos los campos obligatorios del asesor.'
      );
      return;
    }

    // Arma el objeto limpio para enviar al backend, incluyendo password solo si se completó.
    const payload: AsesorRequest = {
      codigoAsesor: (raw.codigoAsesor ?? '').trim(),
      nombre: (raw.nombre ?? '').trim(),
      titulacion: (raw.titulacion ?? '').trim(),
      direccion: (raw.direccion ?? '').trim(),
      username: (raw.username ?? '').trim(),
      ...(raw.password ? { password: raw.password } : {})
    };

    this.cargando.set(true);

    const peticion$ =
      idActual !== null
        ? this.asesorService.actualizar(idActual, payload)
        : this.asesorService.crear(payload);

    // Guarda el resultado, limpia el formulario, avisa al usuario y refresca los listados.
    peticion$.pipe(finalize(() => this.cargando.set(false))).subscribe({
      next: () => {
        this.limpiarFormularioAsesor();
        this.mensajeExitoAsesor.set(
          idActual !== null
            ? 'Asesor actualizado correctamente.'
            : 'Asesor registrado correctamente.'
        );
        this.refrescarTodo();
      },
      error: (err) => {
        this.mensajeErrorAsesor.set(extraerMensajeError(err, 'No se pudo guardar el asesor.'));
      }
    });
  }

  // Elimina el asesor seleccionado actualmente y refresca la vista si la operación tiene éxito.
  eliminarAsesorSeleccionado(): void {
    const idActual = this.idAsesorSeleccionado();
    if (idActual === null) {
      return;
    }

    this.cargando.set(true);
    this.mensajeErrorAsesor.set('');
    this.mensajeExitoAsesor.set('');

    this.asesorService
      .eliminar(idActual)
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: () => {
          this.limpiarFormularioAsesor();
          this.mensajeExitoAsesor.set('Asesor eliminado correctamente.');
          this.refrescarTodo();
        },
        error: (err) => {
          this.mensajeErrorAsesor.set(extraerMensajeError(err, 'No se pudo eliminar el asesor.'));
        }
      });
  }

  // Registra una nueva asignación de empresa y área de mercado para el asesor seleccionado.
  asignarEmpresaYArea(): void {
    this.mensajeErrorAsignacion.set('');
    this.mensajeExitoAsignacion.set('');

    // Verifica que haya un asesor seleccionado antes de intentar asignar.
    const idAsesor = this.idAsesorSeleccionado();
    if (idAsesor === null) {
      this.mensajeErrorAsignacion.set('Seleccioná primero un asesor en la tabla superior.');
      return;
    }

    // Valida que se hayan elegido empresa, área y fecha de inicio.
    const raw = this.asignacionForm.getRawValue();
    if (this.asignacionForm.invalid || raw.idEmpresa === null || raw.idArea === null) {
      this.asignacionForm.markAllAsTouched();
      this.mensajeErrorAsignacion.set(
        'Seleccioná una Empresa, un Área de Mercado y una Fecha de Inicio.'
      );
      return;
    }

    const payload: AsignacionRequest = {
      idAsesor,
      idEmpresa: raw.idEmpresa,
      idArea: raw.idArea,
      fechaInicio: raw.fechaInicio ?? this.fechaHoyIso()
    };

    this.cargando.set(true);

    // Envía la asignación y recarga la tabla de asignaciones del asesor si se guarda bien.
    this.asesorService
      .asignarAsesor(payload)
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: () => {
          this.mensajeExitoAsignacion.set('Asignación registrada correctamente.');
          this.cargarAsignaciones(idAsesor);
        },
        error: (err) => {
          this.mensajeErrorAsignacion.set(
            extraerMensajeError(err, 'No se pudo registrar la asignación.')
          );
        }
      });
  }

  // Limpia la selección actual, vacía las asignaciones mostradas y resetea el formulario de asesor.
  limpiarFormularioAsesor(): void {
    this.asesorSeleccionado.set(null);
    this.idAsesorSeleccionado.set(null);
    this.asignaciones.set([]);
    this.asesorForm.reset({
      codigoAsesor: '',
      nombre: '',
      titulacion: '',
      direccion: '',
      username: '',
      password: ''
    });
  }

  // Devuelve la fecha actual en formato YYYY-MM-DD para inicializar el campo de fecha de inicio.
  private fechaHoyIso(): string {
    return new Date().toISOString().slice(0, 10);
  }
}