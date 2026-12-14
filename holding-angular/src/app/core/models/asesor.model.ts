// Trae las estructuras de empresa y área de mercado para usarlas dentro de las asignaciones.
import { AreaMercado, Empresa } from './empresa.model';

// Guarda los datos completos de un asesor junto con su información de usuario y su especialidad.
export interface Asesor {
  idUsuario: number;
  username: string;
  password?: string;
  nombre: string;
  direccion: string;
  rol: 'ASESOR' | string;
  codigoAsesor: string;
  titulacion: string;
}

// Indica qué campos se envían al servidor cuando se da de alta o se actualiza un asesor.
export interface AsesorRequest {
  username: string;
  password?: string;
  nombre: string;
  direccion: string;
  codigoAsesor: string;
  titulacion: string;
}

// Representa la asignación de un asesor a una empresa y un área de mercado desde una fecha dada.
export interface AsignacionAsesor {
  idAsignacion: number;
  asesor: Asesor;
  empresa: Empresa;
  areaMercado: AreaMercado;
  fechaInicio: string;
}

// Define los identificadores y la fecha que se mandan para registrar una nueva asignación.
export interface AsignacionRequest {
  idAsesor: number;
  idEmpresa: number;
  idArea: number;
  fechaInicio: string;
}