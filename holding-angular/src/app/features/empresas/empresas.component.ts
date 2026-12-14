// Trae las herramientas de Angular, formularios reactivos y RxJS para construir la vista de empresas.
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, finalize } from 'rxjs';
// Importa los modelos de país, área de mercado y empresa.
import { Pais } from '../../core/models/pais.model';
import { AreaMercado } from '../../core/models/area-mercado.model';
import { Empresa, EmpresaRequest } from '../../core/models/empresa.model';
// Importa los servicios de red y el ayudante para extraer mensajes de error.
import { EmpresaService } from '../../core/services/empresa.service';
import { PaisService } from '../../core/services/pais.service';
import { AreaMercadoService } from '../../core/services/area-mercado.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente de gestión de empresas con sus datos generales, relaciones y tabla de registros.
@Component({
  selector: 'app-empresas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="panel-seccion">
      <!-- Bloque superior: formulario de datos y relaciones, botones de acción y mensajes de estado. -->
      <div class="card-bloque">
        <h2>Datos Generales de la Empresa</h2>

        <!-- Formulario para crear o editar una empresa junto con su sede, países de operación y áreas. -->
        <form [formGroup]="form" (ngSubmit)="guardar()">
          <div class="grid-form">
            <div class="campo">
              <label for="nombre">Nombre Empresa:</label>
              <input
                id="nombre"
                type="text"
                formControlName="nombre"
                placeholder="Ej. Centinela CyberSec S.A."
              />
            </div>

            <div class="campo">
              <label for="fechaEntradaHolding">Fecha Entrada:</label>
              <input
                id="fechaEntradaHolding"
                type="date"
                formControlName="fechaEntradaHolding"
              />
            </div>

            <div class="campo">
              <label for="facturacionAnual">Facturación Anual (USD):</label>
              <input
                id="facturacionAnual"
                type="number"
                step="any"
                formControlName="facturacionAnual"
                placeholder="Ej. 48000000"
              />
            </div>

            <div class="campo">
              <label for="ciudadSede">Ciudad Sede:</label>
              <input
                id="ciudadSede"
                type="text"
                formControlName="ciudadSede"
                placeholder="Ej. Madrid"
              />
            </div>

            <div class="campo">
              <label for="idPaisSede">País Sede:</label>
              <select id="idPaisSede" formControlName="idPaisSede">
                <option [ngValue]="null">-- Seleccionar País Sede --</option>
                @for (pais of paises(); track pais.idPais ?? pais.nombre) {
                  <option [ngValue]="pais.idPais ?? null">
                    {{ pais.nombre }} (ID: {{ pais.idPais }})
                  </option>
                }
              </select>
            </div>
          </div>

          <!-- Selectores múltiples para vincular los países donde opera la empresa y sus áreas de mercado. -->
          <div class="grid-relaciones">
            <div class="campo">
              <label for="idsPaisesOperacion">Países donde Opera (Ctrl/Cmd + Clic para varios):</label>
              <select
                id="idsPaisesOperacion"
                multiple
                size="4"
                formControlName="idsPaisesOperacion"
              >
                @for (pais of paises(); track pais.idPais ?? pais.nombre) {
                  <option [ngValue]="pais.idPais ?? null">
                    {{ pais.nombre }} (ID: {{ pais.idPais }})
                  </option>
                }
              </select>
            </div>

            <div class="campo">
              <label for="idsAreasMercado">Áreas de Mercado (Ctrl/Cmd + Clic para varias):</label>
              <select
                id="idsAreasMercado"
                multiple
                size="4"
                formControlName="idsAreasMercado"
              >
                @for (area of areas(); track area.idArea ?? area.nombre) {
                  <option [ngValue]="area.idArea ?? null">
                    {{ area.nombre }} (ID: {{ area.idArea }})
                  </option>
                }
              </select>
            </div>
          </div>
        </form>

        <!-- Barra de acciones para guardar, eliminar la empresa elegida, limpiar el formulario o recargar todo. -->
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
          <button type="button" (click)="refrescarTodo()" [disabled]="cargando()">
            Refrescar Todo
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

      <!-- Tabla con las empresas registradas; hacer clic en una fila carga sus datos para editar o borrar. -->
      <div class="card-bloque tabla-contenedor">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre</th>
              <th>Ingreso</th>
              <th>Facturación</th>
              <th>Sede</th>
              <th>Países Operación</th>
              <th>Áreas</th>
            </tr>
          </thead>
          <tbody>
            @for (empresa of empresas(); track empresa.idEmpresa) {
              <tr
                (click)="seleccionarEmpresa(empresa)"
                [class.fila-seleccionada]="empresa.idEmpresa === idSeleccionado()"
              >
                <td>{{ empresa.idEmpresa }}</td>
                <td>{{ empresa.nombre }}</td>
                <td>{{ empresa.fechaEntradaHolding }}</td>
                <td>{{ empresa.facturacionAnual }}</td>
                <td>{{ formatearSede(empresa) }}</td>
                <td>{{ formatearPaises(empresa) }}</td>
                <td>{{ formatearAreas(empresa) }}</td>
              </tr>
            } @empty {
              <tr>
                <td colspan="7" class="estado-vacio">
                  {{ cargando() ? 'Cargando empresas...' : 'No hay empresas registradas.' }}
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
  styleUrl: './empresas.component.css'
})
export class EmpresasComponent implements OnInit {
  // Inyecta los servicios de empresas, países y áreas de mercado, junto con el constructor de formularios.
  private readonly empresaService = inject(EmpresaService);
  private readonly paisService = inject(PaisService);
  private readonly areaMercadoService = inject(AreaMercadoService);
  private readonly fb = inject(FormBuilder);

  // Guarda en signals los catálogos y listados, la selección actual, el estado de carga y los mensajes.
  readonly empresas = signal<Empresa[]>([]);
  readonly paises = signal<Pais[]>([]);
  readonly areas = signal<AreaMercado[]>([]);
  readonly idSeleccionado = signal<number | null>(null);
  readonly cargando = signal(false);
  readonly mensajeError = signal('');
  readonly mensajeExito = signal('');

  // Define los campos del formulario de empresa y sus valores o validaciones iniciales.
  readonly form = this.fb.group({
    nombre: ['', [Validators.required]],
    fechaEntradaHolding: [this.fechaHoyIso(), [Validators.required]],
    facturacionAnual: [0, [Validators.required]],
    ciudadSede: ['', [Validators.required]],
    idPaisSede: [null as number | null, [Validators.required]],
    idsPaisesOperacion: [[] as number[]],
    idsAreasMercado: [[] as number[]]
  });

  // Al iniciar la pantalla, carga empresas, países y áreas de mercado.
  ngOnInit(): void {
    this.refrescarTodo();
  }

  // Consulta en paralelo empresas, países y áreas para llenar la tabla y los selectores.
  refrescarTodo(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    forkJoin({
      empresas: this.empresaService.listarTodas(),
      paises: this.paisService.listarTodos(),
      areas: this.areaMercadoService.listarTodas()
    })
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: ({ empresas, paises, areas }) => {
          this.empresas.set(empresas);
          this.paises.set(paises);
          this.areas.set(areas);
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudieron cargar los datos de empresas.'));
        }
      });
  }

  // Carga los datos y relaciones de la empresa elegida en el formulario para editarla o borrarla.
  seleccionarEmpresa(empresa: Empresa): void {
    this.idSeleccionado.set(empresa.idEmpresa);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    // Extrae los IDs numéricos de los países de operación y áreas vinculadas a la empresa.
    const idsPaisesOp = (empresa.paisesOperacion ?? [])
      .map((p) => p.idPais)
      .filter((id): id is number => typeof id === 'number');

    const idsAreas = (empresa.areasMercado ?? [])
      .map((a) => a.idArea)
      .filter((id): id is number => typeof id === 'number');

    this.form.setValue({
      nombre: empresa.nombre,
      fechaEntradaHolding: empresa.fechaEntradaHolding,
      facturacionAnual: empresa.facturacionAnual,
      ciudadSede: empresa.ciudadSede,
      idPaisSede: empresa.paisSede?.idPais ?? null,
      idsPaisesOperacion: idsPaisesOp,
      idsAreasMercado: idsAreas
    });
  }

  // Valida el formulario y crea una empresa nueva o actualiza la que estaba seleccionada.
  guardar(): void {
    this.mensajeError.set('');
    this.mensajeExito.set('');

    // Exige completar los campos obligatorios y elegir un país sede antes de enviar.
    const raw = this.form.getRawValue();
    if (this.form.invalid || raw.idPaisSede === null) {
      this.form.markAllAsTouched();
      this.mensajeError.set('Completá los datos obligatorios y seleccioná un País Sede.');
      return;
    }

    // Construye el payload limpio con los tipos y listas que espera el backend.
    const payload: EmpresaRequest = {
      nombre: (raw.nombre ?? '').trim(),
      fechaEntradaHolding: raw.fechaEntradaHolding ?? this.fechaHoyIso(),
      facturacionAnual: Number(raw.facturacionAnual),
      ciudadSede: (raw.ciudadSede ?? '').trim(),
      idPaisSede: raw.idPaisSede,
      idsPaisesOperacion: raw.idsPaisesOperacion ?? [],
      idsAreasMercado: raw.idsAreasMercado ?? []
    };

    const idActual = this.idSeleccionado();
    this.cargando.set(true);

    const peticion$ =
      idActual !== null
        ? this.empresaService.actualizar(idActual, payload)
        : this.empresaService.crear(payload);

    // Envía la petición, limpia el formulario, muestra el mensaje y refresca los datos.
    peticion$.pipe(finalize(() => this.cargando.set(false))).subscribe({
      next: () => {
        this.limpiarFormulario();
        this.mensajeExito.set(
          idActual !== null ? 'Empresa actualizada correctamente.' : 'Empresa registrada correctamente.'
        );
        this.refrescarTodo();
      },
      error: (err) => {
        this.mensajeError.set(extraerMensajeError(err, 'No se pudo guardar la empresa.'));
      }
    });
  }

  // Elimina la empresa seleccionada actualmente y actualiza el listado si todo sale bien.
  eliminarSeleccionada(): void {
    const idActual = this.idSeleccionado();
    if (idActual === null) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.empresaService
      .eliminar(idActual)
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: () => {
          this.limpiarFormulario();
          this.mensajeExito.set('Empresa eliminada correctamente.');
          this.refrescarTodo();
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudo eliminar la empresa.'));
        }
      });
  }

  // Quita la selección actual y restablece el formulario a sus valores por defecto.
  limpiarFormulario(): void {
    this.idSeleccionado.set(null);
    this.form.reset({
      nombre: '',
      fechaEntradaHolding: this.fechaHoyIso(),
      facturacionAnual: 0,
      ciudadSede: '',
      idPaisSede: null,
      idsPaisesOperacion: [],
      idsAreasMercado: []
    });
  }

  // Combina la ciudad y el nombre del país sede para mostrarlos de forma legible en la tabla.
  formatearSede(empresa: Empresa): string {
    const paisNombre = empresa.paisSede?.nombre;
    return paisNombre ? `${empresa.ciudadSede} (${paisNombre})` : empresa.ciudadSede;
  }

  // Une con comas los nombres de los países donde opera la empresa o muestra un guion si no hay.
  formatearPaises(empresa: Empresa): string {
    const lista = empresa.paisesOperacion ?? [];
    return lista.length ? lista.map((p) => p.nombre).join(', ') : '-';
  }

  // Une con comas los nombres de las áreas de mercado de la empresa o muestra un guion si no hay.
  formatearAreas(empresa: Empresa): string {
    const lista = empresa.areasMercado ?? [];
    return lista.length ? lista.map((a) => a.nombre).join(', ') : '-';
  }

  // Devuelve la fecha actual en formato YYYY-MM-DD para inicializar el campo de fecha de ingreso.
  private fechaHoyIso(): string {
    return new Date().toISOString().slice(0, 10);
  }
}