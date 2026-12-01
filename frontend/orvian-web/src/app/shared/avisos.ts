// Utilidades de Angular
import { Component, inject } from '@angular/core';

// Servicio de avisos
import { AvisosService } from '../core/avisos.service';

// Muestra los avisos breves en una esquina de la pantalla, encima de todo lo demás
@Component({
  // Nombre de la etiqueta HTML
  selector: 'app-avisos',
  // Archivo de la plantilla
  templateUrl: './avisos.html',
  // Archivo de los estilos
  styleUrl: './avisos.scss',
})
export class Avisos {
  // Servicio con los avisos visibles, usado por la plantilla
  protected readonly servicio = inject(AvisosService);
}
