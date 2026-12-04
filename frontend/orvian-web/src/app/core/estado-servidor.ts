// Utilidades de Angular
import { Injectable, inject, signal } from '@angular/core';
// Cliente HTTP
import { HttpClient } from '@angular/common/http';
// Operador que se ejecuta al terminar, con éxito o con error
import { finalize } from 'rxjs';

// Dirección de la API según el entorno
import { environment } from '../../environments/environment';

// Si la API no responde en este tiempo, se avisa que está despertando, en milisegundos
const UMBRAL_MS = 4000;

// Detecta cuándo la API está despertando y permite avisarlo; en el plan gratuito de Render se duerme tras 15 minutos sin tráfico
@Injectable({ providedIn: 'root' })
export class EstadoServidor {
  // Cliente HTTP
  private readonly http = inject(HttpClient);
  // Indica si la API está tardando en responder, por lo que hay que mostrar el aviso
  readonly despertando = signal(false);
  // Indica si ya hay una comprobación en curso
  private comprobando = false;

  // Consulta la ruta pública de salud; así la API empieza a despertar mientras la persona escribe sus datos
  comprobar(): void {
    // Si ya hay una comprobación en curso, no se repite
    if (this.comprobando) {
      // Termina
      return;
    }
    // Marca la comprobación como en curso
    this.comprobando = true;
    // Si la respuesta tarda más del umbral, se muestra el aviso
    const temporizador = setTimeout(() => this.despertando.set(true), UMBRAL_MS);
    // Consulta la API
    this.http
      .get(`${environment.apiUrl}/api/health`)
      // Al terminar, con éxito o con error, se quita el aviso y se permite otra comprobación
      .pipe(
        finalize(() => {
          // Cancela el temporizador si la respuesta llegó a tiempo
          clearTimeout(temporizador);
          // Oculta el aviso
          this.despertando.set(false);
          // Libera la comprobación
          this.comprobando = false;
        }),
      )
      // Un error no se muestra aquí: el login o el registro informan sus propios errores
      .subscribe({ error: () => undefined });
  }
}
