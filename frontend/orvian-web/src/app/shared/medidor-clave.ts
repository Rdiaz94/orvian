// Utilidades de Angular
import { Component, computed, input } from '@angular/core';

// Evaluación de la contraseña
import { evaluarContrasena } from '../core/fortaleza';

// Medidor visual de la fortaleza de una contraseña: cuatro barras, una etiqueta y consejos
@Component({
  // Nombre de la etiqueta HTML
  selector: 'app-medidor-clave',
  // Archivo de la plantilla
  templateUrl: './medidor-clave.html',
  // Archivo de los estilos
  styleUrl: './medidor-clave.scss',
})
export class MedidorClave {
  // Contraseña que se evalúa
  readonly clave = input('');
  // Resultado de la evaluación, que se recalcula cuando cambia la contraseña
  protected readonly resultado = computed(() => evaluarContrasena(this.clave()));
  // Las cuatro barras del medidor
  protected readonly barras = [1, 2, 3, 4];
}
