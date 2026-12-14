// Trae las herramientas de Angular, formularios reactivos y RxJS para armar la pantalla de países.
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
// Importa el modelo de país, el servicio de red y el ayudante para leer errores del servidor.
import { Pais } from '../../core/models/pais.model';
import { PaisService } from '../../core/services/pais.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente de gestión de países con su formulario, botones de acción y tabla de registros.
@Component({
  selector: 'app-paises',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="panel-seccion">
      <!-- Bloque superior: formulario de país, botones principales y mensajes de estado. -->
      <div class="card-bloque">
        <h2>Datos del País</h2>

        <!-- Formulario reactivo para cargar o editar nombre, capital, PIB y habitantes. -->
        <form [formGroup]="form" (ngSubmit)="guardar()" class="grid-form">
          <div class="campo">
            <label for="nombre">Nombre:</label>
            <input id="nombre" type="text" formControlName="nombre" placeholder="Ej. Argentina" />
          </div>

          <div class="campo">
            <label for="capital">Capital:</label>
            <input id="capital" type="text" formControlName="capital" placeholder="Ej. Buenos Aires" />
          </div>

          <div class="campo">
            <label for="pib">PIB (USD):</label>
            <input id="pib" type="number" step="any" formControlName="pib" placeholder="Ej. 768206000" />
          </div>

          <div class="campo">
            <label for="numeroHabitantes">Habitantes:</label>
            <input
              id="numeroHabitantes"
              type="number"
              step="1"
              formControlName="numeroHabitantes"
              placeholder="Ej. 45892285"
            />
          </div>
        </form>

        <!-- Barra de acciones para guardar, eliminar el país elegido, limpiar o recargar la lista. -->
        <div class="barra-acciones">
          <button type="button" (click)="guardar()" [disabled]="cargando()">
            Guardar / Actualizar
          </button>
          <button
            type="button"
            (click)="eliminarSeleccionado()"
            [disabled]="cargando() || idSeleccionado() === null"
          >
            Eliminar Seleccionado
          </button>
          <button type="button" (click)="limpiarFormulario()" [disabled]="cargando()">
            Limpiar Formulario
          </button>
          <button type="button" (click)="cargarPaises()" [disabled]="cargando()">
            Refrescar Lista
          </button>
        </div>

        <!-- Mensajes de feedback según el resultado de la operación realizada. -->
        @if (mensajeError()) {
          <p class="alerta error">{{ mensajeError() }}</p>
        }
        @if (mensajeExito()) {
          <p class="alerta exito">{{ mensajeExito() }}</p>
        }
      </div>

      <!-- Tabla con los países registrados; hacer clic en una fila carga sus datos para editar o borrar. -->
      <div class="card-bloque tabla-contenedor">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre</th>
              <th>Capital</th>
              <th>PIB</th>
              <th>Habitantes</th>
            </tr>
          </thead>
          <tbody>
            @for (pais of paises(); track pais.idPais ?? pais.nombre) {
              <tr
                (click)="seleccionarPais(pais)"
                [class.fila-seleccionada]="pais.idPais === idSeleccionado()"
              >
                <td>{{ pais.idPais }}</td>
                <td>{{ pais.nombre }}</td>
                <td>{{ pais.capital }}</td>
                <td>{{ pais.pib }}</td>
                <td>{{ pais.numeroHabitantes }}</td>
              </tr>
            } @empty {
              <tr>
                <td colspan="5" class="estado-vacio">
                  {{ cargando() ? 'Cargando países...' : 'No hay países registrados.' }}
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
  styleUrl: './paises.component.css'
})
export class PaisesComponent implements OnInit {
  // Inyecta el servicio de países y el constructor de formularios reactivos.
  private readonly paisService = inject(PaisService);
  private readonly fb = inject(FormBuilder);

  // Guarda en signals el listado de países, la selección actual, el estado de carga y los mensajes.
  readonly paises = signal<Pais[]>([]);
  readonly idSeleccionado = signal<number | null>(null);
  readonly cargando = signal(false);
  readonly mensajeError = signal('');
  readonly mensajeExito = signal('');

  // Define los campos obligatorios del formulario sin valores nulos.
  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    capital: ['', [Validators.required]],
    pib: [0, [Validators.required]],
    numeroHabitantes: [0, [Validators.required]]
  });

  // Al iniciar el componente, solicita al servidor la lista de países.
  ngOnInit(): void {
    this.cargarPaises();
  }

  // Consulta los países en el backend y actualiza la tabla o muestra un mensaje de error.
  cargarPaises(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    this.paisService
      .listarTodos()
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: (lista) => {
          this.paises.set(lista);
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudieron cargar los países.'));
        }
      });
  }

  // Carga los datos de un país elegido en el formulario para editarlo o eliminarlo.
  seleccionarPais(pais: Pais): void {
    this.idSeleccionado.set(pais.idPais ?? null);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.form.setValue({
      nombre: pais.nombre,
      capital: pais.capital,
      pib: pais.pib,
      numeroHabitantes: pais.numeroHabitantes
    });
  }

  // Valida el formulario y crea un país nuevo o actualiza el que estaba seleccionado.
  guardar(): void {
    this.mensajeError.set('');
    this.mensajeExito.set('');

    // Si algún campo obligatorio está inválido, marca los controles y avisa al usuario.
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.mensajeError.set('Completá todos los campos obligatorios del país.');
      return;
    }

    // Limpia espacios en los textos y asegura valores numéricos para PIB y habitantes.
    const raw = this.form.getRawValue();
    const payload: Pais = {
      nombre: raw.nombre.trim(),
      capital: raw.capital.trim(),
      pib: Number(raw.pib),
      numeroHabitantes: Number(raw.numeroHabitantes)
    };

    const idActual = this.idSeleccionado();
    this.cargando.set(true);

    const peticion$ =
      idActual !== null
        ? this.paisService.actualizar(idActual, { ...payload, idPais: idActual })
        : this.paisService.crear(payload);

    // Envía la petición, limpia el formulario, muestra el mensaje y refresca la lista.
    peticion$.pipe(finalize(() => this.cargando.set(false))).subscribe({
      next: () => {
        this.limpiarFormulario();
        this.mensajeExito.set(
          idActual !== null ? 'País actualizado correctamente.' : 'País registrado correctamente.'
        );
        this.cargarPaises();
      },
      error: (err) => {
        this.mensajeError.set(extraerMensajeError(err, 'No se pudo guardar el país.'));
      }
    });
  }

  // Elimina el país seleccionado actualmente y recarga la tabla si la operación tiene éxito.
  eliminarSeleccionado(): void {
    const idActual = this.idSeleccionado();
    if (idActual === null) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.paisService
      .eliminar(idActual)
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: () => {
          this.limpiarFormulario();
          this.mensajeExito.set('País eliminado correctamente.');
          this.cargarPaises();
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudo eliminar el país.'));
        }
      });
  }

  // Quita la selección actual y restablece los campos del formulario a sus valores iniciales.
  limpiarFormulario(): void {
    this.idSeleccionado.set(null);
    this.form.reset({
      nombre: '',
      capital: '',
      pib: 0,
      numeroHabitantes: 0
    });
  }
}