// Utilidades de Angular
import { Component, computed, input } from '@angular/core';

// Marcador de carga: bloques grises animados que anticipan la forma del contenido
@Component({
  // Nombre de la etiqueta HTML
  selector: 'app-esqueleto',
  // Archivo de la plantilla
  templateUrl: './esqueleto.html',
  // Archivo de los estilos
  styleUrl: './esqueleto.scss',
})
export class Esqueleto {
  // Cantidad de bloques
  readonly cantidad = input(3);
  // Alto de cada bloque, con su unidad
  readonly alto = input('4.5rem');
  // Lista con un elemento por bloque, para recorrerla en la plantilla
  protected readonly filas = computed(() => Array.from({ length: this.cantidad() }, (_, indice) => indice));
}
