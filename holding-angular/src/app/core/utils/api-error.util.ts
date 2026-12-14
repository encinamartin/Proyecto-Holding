// Trae el tipo de respuesta de error HTTP para revisar qué devolvió el servidor ante un fallo.
import { HttpErrorResponse } from '@angular/common/http';

// Obtiene un mensaje entendible desde la respuesta de error del servidor o usa un texto por defecto.
export function extraerMensajeError(err: unknown, mensajePorDefecto: string): string {
  // Verifica si el error viene de una petición HTTP y toma el cuerpo devuelto.
  if (err instanceof HttpErrorResponse) {
    const cuerpo = err.error;

    // Si el cuerpo llegó como texto, intenta leerlo como JSON o devolverlo tal cual si no es JSON.
    if (typeof cuerpo === 'string' && cuerpo.trim().length > 0) {
      try {
        const parseado = JSON.parse(cuerpo) as { error?: unknown; message?: unknown };
        if (typeof parseado.error === 'string' && parseado.error.trim().length > 0) {
          return parseado.error;
        }
        if (typeof parseado.message === 'string' && parseado.message.trim().length > 0) {
          return parseado.message;
        }
      } catch {
        return cuerpo;
      }
    }

    // Si el cuerpo ya es un objeto, busca un texto válido en las propiedades error o message.
    if (cuerpo && typeof cuerpo === 'object') {
      const objetoError = cuerpo as { error?: unknown; message?: unknown };
      if (typeof objetoError.error === 'string' && objetoError.error.trim().length > 0) {
        return objetoError.error;
      }
      if (typeof objetoError.message === 'string' && objetoError.message.trim().length > 0) {
        return objetoError.message;
      }
    }

    // Si el código de estado es 0, avisa que no hubo comunicación con el servidor.
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor backend.';
    }
  }

  // Devuelve el mensaje de respaldo cuando no se pudo extraer uno específico del error.
  return mensajePorDefecto;
}