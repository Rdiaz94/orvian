// Utilidades de Angular
import { Component } from '@angular/core';
// Enlaces entre pantallas
import { RouterLink } from '@angular/router';

// Contacto configurado para ejercer los derechos sobre los datos
import { environment } from '../../../environments/environment';
// Versión y fecha de la política
import { FECHA_POLITICA, VERSION_POLITICA } from '../../core/politica';
// Logo de la marca
import { LogoOrvian } from '../../shared/logo-orvian';

// Pantalla pública con la política de privacidad de Orvian
@Component({
  // Nombre de la etiqueta HTML
  selector: 'app-privacidad',
  // Componentes y utilidades que usa su plantilla
  imports: [RouterLink, LogoOrvian],
  // Archivo de la plantilla
  templateUrl: './privacidad.html',
})
export class PrivacidadPage {
  // Versión vigente de la política
  protected readonly version = VERSION_POLITICA;
  // Fecha de la última actualización
  protected readonly fecha = FECHA_POLITICA;
  // Contacto del equipo; si está vacío, la política remite al docente responsable del curso
  protected readonly contacto = environment.contactoPrivacidad;
}
