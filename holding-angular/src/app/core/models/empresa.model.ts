// Guarda los datos básicos de un país junto con su economía, población y capital.
export interface Pais {
  idPais: number;
  nombre: string;
  pib: number;
  numeroHabitantes: number;
  capital: string;
}

// Indica el identificador, el nombre y la descripción de un área de mercado.
export interface AreaMercado {
  idArea: number;
  nombre: string;
  descripcion: string;
}

// Representa una empresa con todos sus datos y relaciones tal como la devuelve el servidor.
export interface Empresa {
  idEmpresa: number;
  nombre: string;
  fechaEntradaHolding: string;
  facturacionAnual: number;
  ciudadSede: string;
  paisSede: Pais;
  paisesOperacion: Pais[];
  areasMercado: AreaMercado[];
}

// Define los datos e identificadores que se envían al crear o actualizar una empresa.
export interface EmpresaRequest {
  nombre: string;
  fechaEntradaHolding: string;
  facturacionAnual: number;
  ciudadSede: string;
  idPaisSede: number;
  idsPaisesOperacion: number[];
  idsAreasMercado: number[];
}