// Indica qué datos tiene un país al enviarse o recibirse con el servidor.
export interface Pais {
  idPais?: number;
  nombre: string;
  pib: number;
  numeroHabitantes: number;
  capital: string;
}