// Utilidades de Angular
import { Injectable, signal } from '@angular/core';

// Tipos de aviso
export type TipoAviso = 'exito' | 'info' | 'error';

// Un aviso breve que se muestra y desaparece solo
export interface Aviso {
  // Identificador para poder cerrarlo
  id: number;
  // Texto del aviso
  texto: string;
  // Tipo de aviso, que decide el ícono y el color
  tipo: TipoAviso;
}

// Cuánto tiempo se muestra cada aviso, en milisegundos
const DURACION_MS = 4000;
// Cantidad máxima de avisos visibles a la vez
const MAXIMO_VISIBLES = 3;

// Administra los avisos breves de confirmación, por ejemplo «Tarea guardada»
@Injectable({ providedIn: 'root' })
export class AvisosService {
  // Avisos que se están mostrando
  readonly avisos = signal<Aviso[]>([]);
  // Identificador del próximo aviso
  private siguiente = 1;

  // Muestra un aviso; desaparece solo a los pocos segundos
  mostrar(texto: string, tipo: TipoAviso = 'exito'): void {
    // Identificador del aviso nuevo
    const id = this.siguiente++;
    // Conserva los más recientes para que no se acumulen
    this.avisos.update((lista) => [...lista.slice(-(MAXIMO_VISIBLES - 1)), { id, texto, tipo }]);
    // Lo cierra automáticamente
    setTimeout(() => this.cerrar(id), DURACION_MS);
  }

  // Cierra un aviso
  cerrar(id: number): void {
    // Conserva todos menos el indicado
    this.avisos.update((lista) => lista.filter((aviso) => aviso.id !== id));
  }
}
