// Trae las herramientas de Angular, formularios reactivos y RxJS para armar la pantalla de áreas de mercado.
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
// Importa el modelo, el servicio de red y la función para leer errores del servidor.
import { AreaMercado } from '../../core/models/area-mercado.model';
import { AreaMercadoService } from '../../core/services/area-mercado.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente de áreas de mercado con su formulario, acciones y tabla de registros.
@Component({
  selector: 'app-areas-mercado',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="panel-seccion">
      <div class="card-bloque">
        <h2>Datos del Área de Mercado</h2>

        <!-- Formulario para cargar o editar el nombre y la descripción de un área. -->
        <form [formGroup]="form" (ngSubmit)="guardar()" class="grid-form">
          <div class="campo">
            <label for="nombre">Nombre del Área:</label>
            <input
              id="nombre"
              type="text"
              formControlName="nombre"
              placeholder="Ej. Ciberseguridad"
            />
          </div>

          <div class="campo">
            <label for="descripcion">Descripción:</label>
            <input
              id="descripcion"
              type="text"
              formControlName="descripcion"
              placeholder="Ej. Protección de infraestructuras"
            />
          </div>
        </form>

        <!-- Botones principales para guardar, borrar, limpiar el formulario o recargar el listado. -->
        <div class="barra-acciones">
          <button type="button" (click)="guardar()" [disabled]="cargando()">
            Guardar / Actualizar
          </button>
          <button
            type="button"
            (click)="eliminarSeleccionada()"
            [disabled]="cargando() || idSeleccionado() === null"
          >
            Eliminar Seleccionada
          </button>
          <button type="button" (click)="limpiarFormulario()" [disabled]="cargando()">
            Limpiar Formulario
          </button>
          <button type="button" (click)="cargarAreas()" [disabled]="cargando()">
            Refrescar Lista
          </button>
        </div>

        <!-- Mensajes de feedback según el resultado de la última operación. -->
        @if (mensajeError()) {
          <p class="alerta error">{{ mensajeError() }}</p>
        }
        @if (mensajeExito()) {
          <p class="alerta exito">{{ mensajeExito() }}</p>
        }
      </div>

      <!-- Tabla con las áreas de mercado registradas; al hacer clic en una fila se carga para editar o borrar. -->
      <div class="card-bloque tabla-contenedor">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre</th>
              <th>Descripción</th>
            </tr>
          </thead>
          <tbody>
            @for (area of areas(); track area.idArea ?? area.nombre) {
              <tr
                (click)="seleccionarArea(area)"
                [class.fila-seleccionada]="area.idArea === idSeleccionado()"
              >
                <td>{{ area.idArea }}</td>
                <td>{{ area.nombre }}</td>
                <td>{{ area.descripcion }}</td>
              </tr>
            } @empty {
              <tr>
                <td colspan="3" class="estado-vacio">
                  {{ cargando() ? 'Cargando áreas de mercado...' : 'No hay áreas de mercado registradas.' }}
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
  styleUrl: './areas-mercado.component.css'
})
export class AreasMercadoComponent implements OnInit {
  // Inyecta el servicio de áreas de mercado y el constructor de formularios.
  private readonly areaMercadoService = inject(AreaMercadoService);
  private readonly fb = inject(FormBuilder);

  // Guarda el estado reactivo del listado, la selección actual, la carga y los mensajes en pantalla.
  readonly areas = signal<AreaMercado[]>([]);
  readonly idSeleccionado = signal<number | null>(null);
  readonly cargando = signal(false);
  readonly mensajeError = signal('');
  readonly mensajeExito = signal('');

  // Define los campos obligatorios del formulario con valores iniciales vacíos.
  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    descripcion: ['', [Validators.required]]
  });

  // Al iniciar la pantalla, pide al servidor la lista de áreas de mercado.
  ngOnInit(): void {
    this.cargarAreas();
  }

  // Consulta las áreas de mercado en el servidor y actualiza la tabla o muestra un error.
  cargarAreas(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    this.areaMercadoService
      .listarTodas()
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: (lista) => {
          this.areas.set(lista);
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudieron cargar las áreas de mercado.'));
        }
      });
  }

  // Carga los datos de un área elegida en el formulario para poder editarla o eliminarla.
  seleccionarArea(area: AreaMercado): void {
    this.idSeleccionado.set(area.idArea ?? null);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.form.setValue({
      nombre: area.nombre,
      descripcion: area.descripcion
    });
  }

  // Valida el formulario y crea un área nueva o actualiza la que estaba seleccionada.
  guardar(): void {
    this.mensajeError.set('');
    this.mensajeExito.set('');

    // Si falta algún dato obligatorio, marca los campos y avisa al usuario.
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.mensajeError.set('Completá el nombre y la descripción del área de mercado.');
      return;
    }

    // Limpia espacios sobrantes en los textos ingresados.
    const raw = this.form.getRawValue();
    const payload: AreaMercado = {
      nombre: raw.nombre.trim(),
      descripcion: raw.descripcion.trim()
    };

    // Decide si corresponde actualizar un registro existente o crear uno nuevo.
    const idActual = this.idSeleccionado();
    this.cargando.set(true);

    const peticion$ =
      idActual !== null
        ? this.areaMercadoService.actualizar(idActual, {
            ...payload,
            idArea: idActual
          })
        : this.areaMercadoService.crear(payload);

    // Envía la petición, limpia el formulario, muestra el mensaje correspondiente y refresca la lista.
    peticion$.pipe(finalize(() => this.cargando.set(false))).subscribe({
      next: () => {
        this.limpiarFormulario();
        this.mensajeExito.set(
          idActual !== null
            ? 'Área de mercado actualizada correctamente.'
            : 'Área de mercado registrada correctamente.'
        );
        this.cargarAreas();
      },
      error: (err) => {
        this.mensajeError.set(extraerMensajeError(err, 'No se pudo guardar el área de mercado.'));
      }
    });
  }

  // Elimina el área actualmente seleccionada y actualiza el listado si todo sale bien.
  eliminarSeleccionada(): void {
    const idActual = this.idSeleccionado();
    if (idActual === null) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.areaMercadoService
      .eliminar(idActual)
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: () => {
          this.limpiarFormulario();
          this.mensajeExito.set('Área de mercado eliminada correctamente.');
          this.cargarAreas();
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudo eliminar el área de mercado.'));
        }
      });
  }

  // Quita la selección actual y restablece los campos del formulario a vacío.
  limpiarFormulario(): void {
    this.idSeleccionado.set(null);
    this.form.reset({
      nombre: '',
      descripcion: ''
    });
  }
}