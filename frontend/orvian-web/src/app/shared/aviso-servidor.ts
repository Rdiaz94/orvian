// Utilidades de Angular
import { Component, inject } from '@angular/core';

// Estado de la API
import { EstadoServidor } from '../core/estado-servidor';

// Aviso que se muestra solo cuando la API está despertando y tarda en responder
@Component({
  // Nombre de la etiqueta HTML
  selector: 'app-aviso-servidor',
  // Archivo de la plantilla
  templateUrl: './aviso-servidor.html',
})
export class AvisoServidor {
  // Estado de la API, usado por la plantilla
  protected readonly estado = inject(EstadoServidor);
}
