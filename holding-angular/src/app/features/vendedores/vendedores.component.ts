// Trae las herramientas de Angular, signals computados, formularios reactivos y RxJS para la vista de vendedores.
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { forkJoin, finalize } from 'rxjs';
// Importa los modelos de empresa y vendedor.
import { Empresa } from '../../core/models/empresa.model';
import { Vendedor, VendedorRequest } from '../../core/models/vendedor.model';
// Importa los servicios de red y el ayudante para extraer mensajes de error.
import { EmpresaService } from '../../core/services/empresa.service';
import { VendedorService } from '../../core/services/vendedor.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente de gestión de vendedores y su jerarquía comercial (empresa y captador).
@Component({
  selector: 'app-vendedores',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="panel-seccion">
      <!-- Bloque superior: formulario de vendedor, botones de acción y mensajes de feedback. -->
      <div class="card-bloque">
        <h2>Datos del Vendedor y Jerarquía Comercial</h2>

        <!-- Formulario reactivo para crear o editar datos de acceso, empresa, captador y fecha. -->
        <form [formGroup]="form" (ngSubmit)="guardar()" class="grid-form">
          <div class="campo">
            <label for="codigoVendedor">Código Vendedor:</label>
            <input
              id="codigoVendedor"
              type="text"
              formControlName="codigoVendedor"
              placeholder="Ej. 1"
            />
          </div>

          <div class="campo">
            <label for="nombre">Nombre Completo:</label>
            <input
              id="nombre"
              type="text"
              formControlName="nombre"
              placeholder="Ej. Martín Encina"
            />
          </div>

          <div class="campo">
            <label for="direccion">Dirección:</label>
            <input
              id="direccion"
              type="text"
              formControlName="direccion"
              placeholder="Ej. Galileo 2812"
            />
          </div>

          <div class="campo">
            <label for="username">Usuario (Login):</label>
            <input
              id="username"
              type="text"
              formControlName="username"
              placeholder="Ej. Encina"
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

          <div class="campo">
            <label for="idEmpresa">Empresa Asignada:</label>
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
            <label for="idReclutador">Vendedor Captador:</label>
            <select id="idReclutador" formControlName="idReclutador">
              <option [ngValue]="null">-- Ninguno (Vendedor Raíz) --</option>
              @for (candidato of candidatosReclutador(); track candidato.idUsuario) {
                <option [ngValue]="candidato.idUsuario">
                  {{ candidato.nombre }} (Cód: {{ candidato.codigoVendedor }})
                </option>
              }
            </select>
          </div>

          <div class="campo">
            <label for="fechaCaptacion">Fecha Captación:</label>
            <input id="fechaCaptacion" type="date" formControlName="fechaCaptacion" />
          </div>
        </form>

        <!-- Barra de acciones para guardar, eliminar el vendedor elegido, limpiar o refrescar todo. -->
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
          <button type="button" (click)="refrescarTodo()" [disabled]="cargando()">
            Refrescar Todo
          </button>
        </div>

        <!-- Mensajes de error o confirmación según el resultado de la operación realizada. -->
        @if (mensajeError()) {
          <p class="alerta error">{{ mensajeError() }}</p>
        }
        @if (mensajeExito()) {
          <p class="alerta exito">{{ mensajeExito() }}</p>
        }
      </div>

      <!-- Tabla de vendedores registrados; hacer clic en una fila carga sus datos para editar o borrar. -->
      <div class="card-bloque tabla-contenedor">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Código</th>
              <th>Nombre</th>
              <th>Usuario</th>
              <th>Dirección</th>
              <th>Empresa</th>
              <th>Captado Por</th>
              <th>Fecha Captación</th>
            </tr>
          </thead>
          <tbody>
            @for (vendedor of vendedores(); track vendedor.idUsuario) {
              <tr
                (click)="seleccionarVendedor(vendedor)"
                [class.fila-seleccionada]="vendedor.idUsuario === idSeleccionado()"
              >
                <td>{{ vendedor.idUsuario }}</td>
                <td>{{ vendedor.codigoVendedor }}</td>
                <td>{{ vendedor.nombre }}</td>
                <td>{{ vendedor.username }}</td>
                <td>{{ vendedor.direccion }}</td>
                <td>{{ vendedor.empresa.nombre }}</td>
                <td>{{ vendedor.reclutador?.nombre ?? 'Ninguno' }}</td>
                <td>{{ vendedor.fechaCaptacion ?? '' }}</td>
              </tr>
            } @empty {
              <tr>
                <td colspan="8" class="estado-vacio">
                  {{ cargando() ? 'Cargando vendedores...' : 'No hay vendedores registrados.' }}
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
  styleUrl: './vendedores.component.css'
})
export class VendedoresComponent implements OnInit {
  // Inyecta los servicios de vendedores y empresas, junto con el constructor de formularios.
  private readonly vendedorService = inject(VendedorService);
  private readonly empresaService = inject(EmpresaService);
  private readonly fb = inject(FormBuilder);

  // Guarda en signals los listados, la selección actual, el estado de carga y los mensajes.
  readonly vendedores = signal<Vendedor[]>([]);
  readonly empresas = signal<Empresa[]>([]);
  readonly idSeleccionado = signal<number | null>(null);
  readonly cargando = signal(false);
  readonly mensajeError = signal('');
  readonly mensajeExito = signal('');

  // Define los campos del formulario de vendedor y sus validaciones iniciales.
  readonly form = this.fb.group({
    codigoVendedor: ['', [Validators.required]],
    nombre: ['', [Validators.required]],
    direccion: ['', [Validators.required]],
    username: ['', [Validators.required]],
    password: [''],
    idEmpresa: [null as number | null, [Validators.required]],
    idReclutador: [null as number | null],
    fechaCaptacion: [this.fechaHoyIso() as string | null]
  });

  // Observa cambios en la empresa seleccionada para filtrar el combo de captadores en tiempo real.
  private readonly empresaSeleccionada = toSignal(this.form.controls.idEmpresa.valueChanges, {
    initialValue: this.form.controls.idEmpresa.value
  });

  // Filtra captadores por la misma empresa asignada y excluye al vendedor actualmente seleccionado.
  readonly candidatosReclutador = computed(() => {
    const idEmpresa = this.empresaSeleccionada();
    if (idEmpresa === null) {
      return [];
    }
    const seleccionado = this.idSeleccionado();
    return this.vendedores().filter(
      (v) => v.idUsuario !== seleccionado && v.empresa?.idEmpresa === idEmpresa
    );
  });

  // Al iniciar la pantalla, carga los vendedores y las empresas disponibles y sincroniza captador/empresa.
  ngOnInit(): void {
    this.form.controls.idEmpresa.valueChanges.subscribe((idEmpresa) => {
      const idReclutadorActual = this.form.controls.idReclutador.value;
      if (idReclutadorActual === null) {
        return;
      }
      const reclutadorValido = this.vendedores().some(
        (v) => v.idUsuario === idReclutadorActual && v.empresa?.idEmpresa === idEmpresa
      );
      if (!reclutadorValido) {
        this.form.controls.idReclutador.setValue(null, { emitEvent: false });
      }
    });

    this.refrescarTodo();
  }

  // Consulta en paralelo vendedores y empresas para llenar la tabla y los selectores.
  refrescarTodo(): void {
    this.cargando.set(true);
    this.mensajeError.set('');

    forkJoin({
      vendedores: this.vendedorService.listarTodos(),
      empresas: this.empresaService.listarTodas()
    })
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: ({ vendedores, empresas }) => {
          this.vendedores.set(vendedores);
          this.empresas.set(empresas);
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudieron cargar los vendedores.'));
        }
      });
  }

  // Carga los datos del vendedor elegido en el formulario para editarlo o eliminarlo.
  seleccionarVendedor(vendedor: Vendedor): void {
    this.idSeleccionado.set(vendedor.idUsuario);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.form.setValue(
      {
        codigoVendedor: vendedor.codigoVendedor,
        nombre: vendedor.nombre,
        direccion: vendedor.direccion,
        username: vendedor.username,
        password: '',
        idEmpresa: vendedor.empresa?.idEmpresa ?? null,
        idReclutador: vendedor.reclutador?.idUsuario ?? null,
        fechaCaptacion: vendedor.fechaCaptacion ?? this.fechaHoyIso()
      },
      { emitEvent: false }
    );
  }

  // Valida los datos del vendedor y crea uno nuevo o actualiza el seleccionado.
  guardar(): void {
    this.mensajeError.set('');
    this.mensajeExito.set('');

    const raw = this.form.getRawValue();
    const idActual = this.idSeleccionado();
    const esCreacion = idActual === null;

    // Exige campos obligatorios, empresa asignada y contraseña cuando se crea un vendedor nuevo.
    if (this.form.invalid || raw.idEmpresa === null || (esCreacion && !(raw.password ?? '').trim())) {
      this.form.markAllAsTouched();
      this.mensajeError.set(
        esCreacion
          ? 'Completá todos los campos obligatorios, incluyendo contraseña y empresa asignada.'
          : 'Completá los campos obligatorios y seleccioná una empresa asignada.'
      );
      return;
    }

    // Refuerzo en UI: el captador debe pertenecer a la misma empresa que el vendedor.
    if (raw.idReclutador !== null) {
      const reclutador = this.vendedores().find((v) => v.idUsuario === raw.idReclutador);
      if (reclutador && reclutador.empresa?.idEmpresa !== raw.idEmpresa) {
        this.mensajeError.set(
          'El vendedor captador debe pertenecer a la misma empresa que el vendedor.'
        );
        return;
      }
    }

    // Arma el objeto limpio para enviar al backend, incluyendo password solo si se ingresó.
    const payload: VendedorRequest = {
      codigoVendedor: (raw.codigoVendedor ?? '').trim(),
      nombre: (raw.nombre ?? '').trim(),
      direccion: (raw.direccion ?? '').trim(),
      username: (raw.username ?? '').trim(),
      ...(raw.password ? { password: raw.password } : {}),
      idEmpresa: raw.idEmpresa,
      idReclutador: raw.idReclutador,
      fechaCaptacion: raw.fechaCaptacion ? raw.fechaCaptacion : null
    };

    this.cargando.set(true);

    const peticion$ =
      idActual !== null
        ? this.vendedorService.actualizar(idActual, payload)
        : this.vendedorService.crear(payload);

    // Guarda el cambio, limpia el formulario, muestra el aviso y refresca los listados.
    peticion$.pipe(finalize(() => this.cargando.set(false))).subscribe({
      next: () => {
        this.limpiarFormulario();
        this.mensajeExito.set(
          idActual !== null
            ? 'Vendedor actualizado correctamente.'
            : 'Vendedor registrado correctamente.'
        );
        this.refrescarTodo();
      },
      error: (err) => {
        this.mensajeError.set(extraerMensajeError(err, 'No se pudo guardar el vendedor.'));
      }
    });
  }

  // Elimina el vendedor seleccionado actualmente y refresca la vista si la operación tiene éxito.
  eliminarSeleccionado(): void {
    const idActual = this.idSeleccionado();
    if (idActual === null) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.vendedorService
      .eliminar(idActual)
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: () => {
          this.limpiarFormulario();
          this.mensajeExito.set('Vendedor eliminado correctamente.');
          this.refrescarTodo();
        },
        error: (err) => {
          this.mensajeError.set(extraerMensajeError(err, 'No se pudo eliminar el vendedor.'));
        }
      });
  }

  // Quita la selección actual y restablece el formulario a sus valores por defecto.
  limpiarFormulario(): void {
    this.idSeleccionado.set(null);
    this.form.reset({
      codigoVendedor: '',
      nombre: '',
      direccion: '',
      username: '',
      password: '',
      idEmpresa: null,
      idReclutador: null,
      fechaCaptacion: this.fechaHoyIso()
    });
  }

  // Devuelve la fecha actual en formato YYYY-MM-DD para inicializar el campo de captación.
  private fechaHoyIso(): string {
    return new Date().toISOString().slice(0, 10);
  }
}