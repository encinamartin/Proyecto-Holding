// Guarda los datos básicos de una empresa tal como llegan dentro de la información del vendedor.
export interface EmpresaResumen {
  idEmpresa: number;
  nombre: string;
  fechaEntradaHolding?: string;
  facturacionAnual?: number;
  ciudadSede?: string;
}

// Representa a un vendedor con sus datos de usuario, su código, su empresa y quién lo reclutó.
export interface Vendedor {
  idUsuario: number;
  username: string;
  password?: string;
  nombre: string;
  direccion: string;
  rol: 'VENDEDOR' | string;
  codigoVendedor: string;
  empresa: EmpresaResumen;
  reclutador: Vendedor | null;
  fechaCaptacion: string | null;
}

// Indica qué campos se envían al servidor al dar de alta o modificar un vendedor.
export interface VendedorRequest {
  username: string;
  password?: string;
  nombre: string;
  direccion: string;
  codigoVendedor: string;
  idEmpresa: number;
  idReclutador: number | null;
  fechaCaptacion: string | null;
}