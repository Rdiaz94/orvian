// Servicio que se prueba
import { AvisosService } from './avisos.service';

// Pruebas de los avisos breves
describe('AvisosService', () => {
  // Servicio en prueba
  let servicio: AvisosService;

  // Crea un servicio nuevo y usa relojes simulados antes de cada prueba
  beforeEach(() => {
    // Controla el paso del tiempo
    vi.useFakeTimers();
    // Servicio limpio
    servicio = new AvisosService();
  });

  // Restaura el reloj real después de cada prueba
  afterEach(() => vi.useRealTimers());

  // Mostrar
  it('muestra un aviso de éxito por defecto', () => {
    // Muestra un aviso
    servicio.mostrar('Tarea guardada');
    // Queda visible con el tipo de éxito
    expect(servicio.avisos()).toMatchObject([{ texto: 'Tarea guardada', tipo: 'exito' }]);
  });

  // Desaparición automática
  it('el aviso desaparece solo a los 4 segundos', () => {
    // Muestra un aviso
    servicio.mostrar('Recurso borrado');
    // A los 3 segundos sigue visible
    vi.advanceTimersByTime(3000);
    expect(servicio.avisos()).toHaveLength(1);
    // A los 4 segundos desaparece
    vi.advanceTimersByTime(1000);
    expect(servicio.avisos()).toHaveLength(0);
  });

  // Límite
  it('no acumula más de tres avisos y conserva los más recientes', () => {
    // Muestra cuatro avisos
    for (const texto of ['uno', 'dos', 'tres', 'cuatro']) {
      // Muestra el aviso
      servicio.mostrar(texto);
    }
    // Quedan los tres últimos
    expect(servicio.avisos().map((aviso) => aviso.texto)).toEqual(['dos', 'tres', 'cuatro']);
  });

  // Cierre manual
  it('permite cerrar un aviso a mano', () => {
    // Muestra un aviso
    servicio.mostrar('Grupo creado');
    // Lo cierra
    servicio.cerrar(servicio.avisos()[0].id);
    // No queda ninguno
    expect(servicio.avisos()).toHaveLength(0);
  });
});
