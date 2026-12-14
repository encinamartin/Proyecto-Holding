// Indica el usuario y la contraseña que se envían para iniciar sesión en el sistema.
export interface LoginRequest {
  username: string;
  password: string;
}

// Guarda los datos básicos y el rol que devuelve el servidor cuando el ingreso es válido.
export interface LoginResponse {
  idUsuario: number;
  username: string;
  nombre: string;
  direccion: string;
  rol: 'ADMIN' | 'VENDEDOR' | 'ASESOR' | string;
}