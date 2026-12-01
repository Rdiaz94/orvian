// Decorador de componentes
import { Component } from '@angular/core';
// Lugar donde se muestran las pantallas
import { RouterOutlet } from '@angular/router';

// Avisos breves de confirmación
import { Avisos } from './shared/avisos';

// Componente raíz: solo aloja las pantallas según la ruta
@Component({
  // Nombre de la etiqueta HTML
  selector: 'app-root',
  // Componentes que usa su plantilla
  imports: [RouterOutlet, Avisos],
  // Plantilla del componente
  template: '<router-outlet /><app-avisos />',
})
export class App {}
