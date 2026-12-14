// Trae las herramientas de Angular, formularios reactivos, ruteo y RxJS para la pantalla de inicio de sesión.
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
// Importa el servicio de autenticación y el ayudante para leer errores del servidor.
import { AuthService } from '../../core/services/auth.service';
import { extraerMensajeError } from '../../core/utils/api-error.util';

// Define el componente de login con su formulario de usuario y contraseña y mensajes de error.
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="login-wrapper">
      <div class="login-card">
        <!-- Encabezado con el nombre del holding y el título de acceso. -->
        <div class="login-header">
          <span class="login-subtitulo">Grupo INSPT</span>
          <h1>Iniciar Sesión</h1>
        </div>

        <!-- Formulario reactivo para ingresar usuario y contraseña y enviarlos al autenticarse. -->
        <form [formGroup]="form" (ngSubmit)="ingresar()" class="login-form">
          <div class="campo">
            <label for="username">Usuario:</label>
            <input
              id="username"
              type="text"
              formControlName="username"
              placeholder="Ej. admin"
              autocomplete="username"
            />
          </div>

          <div class="campo">
            <label for="password">Contraseña:</label>
            <input
              id="password"
              type="password"
              formControlName="password"
              placeholder="Ingresá tu contraseña"
              autocomplete="current-password"
            />
          </div>

          <button type="submit" class="btn-ingresar" [disabled]="cargando">
            {{ cargando ? 'Ingresando...' : 'Ingresar al Sistema' }}
          </button>
        </form>

        <!-- Muestra el mensaje de error si las credenciales fallan o faltan datos. -->
        @if (mensajeError) {
          <p class="alerta error">{{ mensajeError }}</p>
        }
      </div>
    </section>
  `,
  styleUrl: './login.component.css'
})
export class LoginComponent {
  // Inyecta el servicio de sesión, el router para navegar y el constructor de formularios.
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  // Controla si se está enviando el formulario y guarda el texto de error a mostrar.
  cargando = false;
  mensajeError = '';

  // Define los campos obligatorios de usuario y contraseña.
  readonly form = this.fb.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]]
  });

  // Valida los campos, intenta iniciar sesión y navega a /paises si el acceso es válido.
  ingresar(): void {
    this.mensajeError = '';

    // Si falta usuario o contraseña, marca los campos y avisa antes de llamar al servidor.
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.mensajeError = 'Ingresá tu usuario y contraseña.';
      return;
    }

    // Toma los valores ingresados, limpia espacios del usuario y activa el estado de carga.
    const { username, password } = this.form.getRawValue();
    this.cargando = true;

    // Envía las credenciales y, si responden bien, redirige; si fallan, muestra el error.
    this.authService
      .login({
        username: (username ?? '').trim(),
        password: password ?? ''
      })
      .pipe(finalize(() => (this.cargando = false)))
      .subscribe({
        next: () => {
          void this.router.navigate(['/paises']);
        },
        error: (err) => {
          this.mensajeError = extraerMensajeError(err, 'Usuario o contraseña incorrectos.');
        }
      });
  }
}