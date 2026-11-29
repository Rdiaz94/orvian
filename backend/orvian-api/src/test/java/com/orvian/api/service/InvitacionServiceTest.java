// Paquete de las pruebas de la capa de servicio
package com.orvian.api.service;

// Verificaciones legibles de AssertJ
import static org.assertj.core.api.Assertions.assertThat;
// Verificación de excepciones de AssertJ
import static org.assertj.core.api.Assertions.assertThatThrownBy;
// Comodín para cualquier argumento en Mockito
import static org.mockito.ArgumentMatchers.any;
// Verifica que un método nunca se llamó
import static org.mockito.Mockito.never;
// Verifica que un método se llamó
import static org.mockito.Mockito.verify;
// Define el comportamiento de un objeto simulado
import static org.mockito.Mockito.when;

// Lista de elementos
import java.util.List;
// Contenedor para un valor que puede no existir
import java.util.Optional;

// Anotación que marca un método como prueba
import org.junit.jupiter.api.BeforeEach;
// Anotación que marca un método como prueba
import org.junit.jupiter.api.Test;
// Anotación para ejecutar la prueba con Mockito
import org.junit.jupiter.api.extension.ExtendWith;
// Captura los argumentos con que se llamó a un simulado
import org.mockito.ArgumentCaptor;
// Crea un objeto simulado
import org.mockito.Mock;
// Extensión de Mockito para JUnit 5
import org.mockito.junit.jupiter.MockitoExtension;
// Permite asignar campos sin método asignador, como el identificador
import org.springframework.test.util.ReflectionTestUtils;

// Datos de entrada con el correo de la persona
import com.orvian.api.dto.IntegranteRequest;
// Datos públicos del grupo
import com.orvian.api.dto.GrupoResponse;
// Invitación vista por el líder
import com.orvian.api.dto.InvitacionEnviadaResponse;
// Invitación vista por la persona invitada
import com.orvian.api.dto.InvitacionRecibidaResponse;
// Respuesta con un mensaje
import com.orvian.api.dto.MensajeResponse;
// Estados de una invitación
import com.orvian.api.entity.EstadoInvitacion;
// Entidad de grupos
import com.orvian.api.entity.Grupo;
// Entidad de invitaciones
import com.orvian.api.entity.Invitacion;
// Entidad de membresías
import com.orvian.api.entity.MembresiaGrupo;
// Roles dentro de un grupo
import com.orvian.api.entity.RolGrupo;
// Entidad de usuarios
import com.orvian.api.entity.Usuario;
// Excepción cuando algo no existe
import com.orvian.api.exception.NoEncontradoException;
// Excepción cuando falta permiso
import com.orvian.api.exception.PermisoInsuficienteException;
// Excepción cuando se incumple una regla de negocio
import com.orvian.api.exception.SolicitudInvalidaException;
// Repositorio de invitaciones
import com.orvian.api.repository.InvitacionRepository;
// Repositorio de membresías
import com.orvian.api.repository.MembresiaGrupoRepository;
// Repositorio de usuarios
import com.orvian.api.repository.UsuarioRepository;

// Activa Mockito en esta clase de pruebas
@ExtendWith(MockitoExtension.class)
// Pruebas del servicio de invitaciones sin base de datos
class InvitacionServiceTest {

    // Identificador de la líder en las pruebas
    private static final Long ANA = 1L;
    // Identificador del invitado en las pruebas
    private static final Long LUIS = 2L;
    // Identificador del grupo en las pruebas
    private static final Long GRUPO = 7L;
    // Identificador de la invitación en las pruebas
    private static final Long INVITACION = 5L;
    // Correo de Luis ya normalizado
    private static final String CORREO_LUIS = "luis@correo.com";

    // Repositorio de invitaciones simulado
    @Mock
    private InvitacionRepository invitaciones;

    // Repositorio de membresías simulado
    @Mock
    private MembresiaGrupoRepository membresias;

    // Repositorio de usuarios simulado
    @Mock
    private UsuarioRepository usuarios;

    // Servicio real que se arma con los simulados y las reglas de acceso reales
    private InvitacionService servicio;

    // Líder del grupo
    private final Usuario ana = new Usuario("Ana", "ana@correo.com", "hash", "Ingeniería", 5);
    // Persona invitada
    private final Usuario luis = new Usuario("Luis", CORREO_LUIS, "hash", "Ingeniería", 4);
    // Grupo de las pruebas
    private final Grupo grupo = new Grupo("Orvian Team", ana);

    // Se ejecuta antes de cada prueba
    @BeforeEach
    // Arma el servicio con el mismo cableado que usa la aplicación y asigna los identificadores
    void preparar() {
        // Las reglas de acceso son reales y consultan el repositorio simulado
        servicio = new InvitacionService(invitaciones, membresias, usuarios, new AccesoGrupo(membresias));
        // Identificador de Ana
        ReflectionTestUtils.setField(ana, "id", ANA);
        // Identificador de Luis
        ReflectionTestUtils.setField(luis, "id", LUIS);
        // Identificador del grupo
        ReflectionTestUtils.setField(grupo, "id", GRUPO);
    }

    // Hace que Ana sea integrante del grupo con el rol indicado
    private void anaComo(RolGrupo rol) {
        // Consulta de pertenencia
        when(membresias.findByGrupoIdAndUsuarioId(GRUPO, ANA)).thenReturn(Optional.of(new MembresiaGrupo(grupo, ana, rol)));
    }

    // Crea una invitación pendiente de Ana para Luis
    private Invitacion invitacionParaLuis() {
        // Invitación de ejemplo
        return new Invitacion(grupo, CORREO_LUIS, ana);
    }

    // Marca el método como prueba
    @Test
    // La invitación se guarda pendiente, con el correo normalizado y a nombre de la líder
    void elLiderInvitaYSeGuardaPendiente() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // La cuenta de Luis existe y todavía no es integrante
        when(usuarios.findByCorreo(CORREO_LUIS)).thenReturn(Optional.of(luis));
        // Captura la invitación que se guarda
        ArgumentCaptor<Invitacion> captura = ArgumentCaptor.forClass(Invitacion.class);

        // Invita con espacios y mayúsculas
        MensajeResponse respuesta = servicio.invitar(ANA, GRUPO, new IntegranteRequest("  LUIS@Correo.com "));

        // Se guardó una invitación
        verify(invitaciones).save(captura.capture());
        // Con el correo normalizado
        assertThat(captura.getValue().getCorreoInvitado()).isEqualTo(CORREO_LUIS);
        // Pendiente
        assertThat(captura.getValue().getEstado()).isEqualTo(EstadoInvitacion.PENDIENTE);
        // A nombre de la líder
        assertThat(captura.getValue().getInvitadoPor()).isSameAs(ana);
        // La respuesta confirma el envío
        assertThat(respuesta.mensaje()).contains("Invitación enviada");
    }

    // Marca el método como prueba
    @Test
    // Si la cuenta no existe se responde igual y la invitación queda esperando, para no revelar qué correos están registrados
    void unaCuentaInexistenteRecibeLaMismaRespuesta() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);

        // Invita a un correo sin cuenta
        MensajeResponse respuesta = servicio.invitar(ANA, GRUPO, new IntegranteRequest("nadie@correo.com"));

        // Se guardó igualmente
        verify(invitaciones).save(any(Invitacion.class));
        // Y el mensaje es el mismo
        assertThat(respuesta.mensaje()).contains("Invitación enviada");
    }

    // Marca el método como prueba
    @Test
    // Si la persona ya es integrante no se crea nada, pero la respuesta es la misma
    void siYaEsIntegranteNoCreaInvitacion() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // La cuenta de Luis existe y ya es integrante
        when(usuarios.findByCorreo(CORREO_LUIS)).thenReturn(Optional.of(luis));
        // Ya pertenece al grupo
        when(membresias.existsByGrupoIdAndUsuarioId(GRUPO, LUIS)).thenReturn(true);

        // Invita
        MensajeResponse respuesta = servicio.invitar(ANA, GRUPO, new IntegranteRequest(CORREO_LUIS));

        // No se guardó nada
        verify(invitaciones, never()).save(any(Invitacion.class));
        // La respuesta no delata nada
        assertThat(respuesta.mensaje()).contains("Invitación enviada");
    }

    // Marca el método como prueba
    @Test
    // Si ya hay una invitación pendiente para ese correo no se duplica
    void siYaHayInvitacionPendienteNoSeDuplica() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // Ya existe una pendiente
        when(invitaciones.existsByGrupoIdAndCorreoInvitadoAndEstado(GRUPO, CORREO_LUIS, EstadoInvitacion.PENDIENTE)).thenReturn(true);

        // Invita otra vez
        servicio.invitar(ANA, GRUPO, new IntegranteRequest(CORREO_LUIS));

        // No se guardó otra
        verify(invitaciones, never()).save(any(Invitacion.class));
    }

    // Marca el método como prueba
    @Test
    // Un grupo no puede acumular más de 20 invitaciones pendientes
    void rechazaMasDeVeinteInvitacionesPendientes() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // Ya hay 20 pendientes
        when(invitaciones.countByGrupoIdAndEstado(GRUPO, EstadoInvitacion.PENDIENTE)).thenReturn(20L);

        // Debe fallar con una solicitud inválida
        assertThatThrownBy(() -> servicio.invitar(ANA, GRUPO, new IntegranteRequest(CORREO_LUIS))).isInstanceOf(SolicitudInvalidaException.class);

        // No se guardó nada
        verify(invitaciones, never()).save(any(Invitacion.class));
    }

    // Marca el método como prueba
    @Test
    // Un miembro común no puede invitar
    void soloElLiderInvita() {
        // Ana es miembro común
        anaComo(RolGrupo.MIEMBRO);

        // Debe fallar por falta de permiso
        assertThatThrownBy(() -> servicio.invitar(ANA, GRUPO, new IntegranteRequest(CORREO_LUIS))).isInstanceOf(PermisoInsuficienteException.class);

        // No se guardó nada
        verify(invitaciones, never()).save(any(Invitacion.class));
    }

    // Marca el método como prueba
    @Test
    // Quien no pertenece al grupo recibe 404, como si el grupo no existiera
    void quienNoPerteneceRecibeNoEncontrado() {
        // Ana no es integrante
        when(membresias.findByGrupoIdAndUsuarioId(GRUPO, ANA)).thenReturn(Optional.empty());

        // Debe fallar como no encontrado
        assertThatThrownBy(() -> servicio.invitar(ANA, GRUPO, new IntegranteRequest(CORREO_LUIS))).isInstanceOf(NoEncontradoException.class);
    }

    // Marca el método como prueba
    @Test
    // El líder ve las invitaciones pendientes de su grupo
    void elLiderListaLasInvitacionesPendientes() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // Hay una pendiente
        when(invitaciones.findByGrupoIdAndEstadoOrderByFechaCreacionDesc(GRUPO, EstadoInvitacion.PENDIENTE)).thenReturn(List.of(invitacionParaLuis()));

        // Lista las invitaciones
        List<InvitacionEnviadaResponse> lista = servicio.listarEnviadas(ANA, GRUPO);

        // Hay una y muestra el correo al que se envió
        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).correo()).isEqualTo(CORREO_LUIS);
    }

    // Marca el método como prueba
    @Test
    // El líder puede cancelar una invitación pendiente
    void elLiderCancelaUnaInvitacion() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // La invitación existe y está pendiente
        Invitacion invitacion = invitacionParaLuis();
        when(invitaciones.findByIdAndGrupoIdAndEstado(INVITACION, GRUPO, EstadoInvitacion.PENDIENTE)).thenReturn(Optional.of(invitacion));

        // Cancela
        servicio.cancelar(ANA, GRUPO, INVITACION);

        // Quedó cancelada, con la fecha de respuesta
        assertThat(invitacion.getEstado()).isEqualTo(EstadoInvitacion.CANCELADA);
        assertThat(invitacion.getFechaRespuesta()).isNotNull();
    }

    // Marca el método como prueba
    @Test
    // Cancelar una invitación que no es de ese grupo responde como no encontrada
    void cancelarUnaInvitacionAjenaDaNoEncontrado() {
        // Ana es líder
        anaComo(RolGrupo.LIDER);
        // La invitación no existe en ese grupo
        when(invitaciones.findByIdAndGrupoIdAndEstado(INVITACION, GRUPO, EstadoInvitacion.PENDIENTE)).thenReturn(Optional.empty());

        // Debe fallar como no encontrada
        assertThatThrownBy(() -> servicio.cancelar(ANA, GRUPO, INVITACION)).isInstanceOf(NoEncontradoException.class);
    }

    // Marca el método como prueba
    @Test
    // La persona ve las invitaciones dirigidas a su correo, con el nombre del grupo y de quien invitó
    void laPersonaVeSusInvitacionesRecibidas() {
        // Luis existe
        when(usuarios.findById(LUIS)).thenReturn(Optional.of(luis));
        // Tiene una invitación pendiente
        when(invitaciones.findByCorreoInvitadoAndEstadoOrderByFechaCreacionDesc(CORREO_LUIS, EstadoInvitacion.PENDIENTE)).thenReturn(List.of(invitacionParaLuis()));

        // Lista las invitaciones
        List<InvitacionRecibidaResponse> lista = servicio.listarRecibidas(LUIS);

        // Hay una con los datos esperados
        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).grupoNombre()).isEqualTo("Orvian Team");
        assertThat(lista.get(0).invitadoPorNombre()).isEqualTo("Ana");
    }

    // Marca el método como prueba
    @Test
    // Al aceptar se crea la membresía como miembro y la invitación queda aceptada
    void aceptarCreaLaMembresiaComoMiembro() {
        // Luis existe
        when(usuarios.findById(LUIS)).thenReturn(Optional.of(luis));
        // La invitación es suya y está pendiente
        Invitacion invitacion = invitacionParaLuis();
        when(invitaciones.findByIdAndCorreoInvitadoAndEstado(INVITACION, CORREO_LUIS, EstadoInvitacion.PENDIENTE)).thenReturn(Optional.of(invitacion));
        // Captura la membresía que se guarda
        ArgumentCaptor<MembresiaGrupo> captura = ArgumentCaptor.forClass(MembresiaGrupo.class);

        // Acepta
        GrupoResponse respuesta = servicio.aceptar(LUIS, INVITACION);

        // Se guardó la membresía
        verify(membresias).save(captura.capture());
        // De Luis, como miembro
        assertThat(captura.getValue().getUsuario()).isSameAs(luis);
        assertThat(captura.getValue().getRolGrupo()).isEqualTo(RolGrupo.MIEMBRO);
        // La invitación quedó aceptada
        assertThat(invitacion.getEstado()).isEqualTo(EstadoInvitacion.ACEPTADA);
        // La respuesta es el grupo con el papel de miembro
        assertThat(respuesta.nombre()).isEqualTo("Orvian Team");
        assertThat(respuesta.miRol()).isEqualTo(RolGrupo.MIEMBRO);
    }

    // Marca el método como prueba
    @Test
    // Si ya era integrante, aceptar no duplica la membresía
    void aceptarNoDuplicaLaMembresia() {
        // Luis existe
        when(usuarios.findById(LUIS)).thenReturn(Optional.of(luis));
        // La invitación es suya y está pendiente
        Invitacion invitacion = invitacionParaLuis();
        when(invitaciones.findByIdAndCorreoInvitadoAndEstado(INVITACION, CORREO_LUIS, EstadoInvitacion.PENDIENTE)).thenReturn(Optional.of(invitacion));
        // Ya pertenece al grupo
        when(membresias.existsByGrupoIdAndUsuarioId(GRUPO, LUIS)).thenReturn(true);

        // Acepta
        servicio.aceptar(LUIS, INVITACION);

        // No se guardó otra membresía
        verify(membresias, never()).save(any(MembresiaGrupo.class));
        // La invitación quedó aceptada
        assertThat(invitacion.getEstado()).isEqualTo(EstadoInvitacion.ACEPTADA);
    }

    // Marca el método como prueba
    @Test
    // Una invitación dirigida a otro correo responde como si no existiera
    void aceptarUnaInvitacionAjenaDaNoEncontrado() {
        // Luis existe
        when(usuarios.findById(LUIS)).thenReturn(Optional.of(luis));
        // No hay ninguna invitación pendiente con ese identificador para su correo
        when(invitaciones.findByIdAndCorreoInvitadoAndEstado(INVITACION, CORREO_LUIS, EstadoInvitacion.PENDIENTE)).thenReturn(Optional.empty());

        // Debe fallar como no encontrada
        assertThatThrownBy(() -> servicio.aceptar(LUIS, INVITACION)).isInstanceOf(NoEncontradoException.class);

        // No se creó ninguna membresía
        verify(membresias, never()).save(any(MembresiaGrupo.class));
    }

    // Marca el método como prueba
    @Test
    // Rechazar marca la invitación y no crea ninguna membresía
    void rechazarMarcaLaInvitacion() {
        // Luis existe
        when(usuarios.findById(LUIS)).thenReturn(Optional.of(luis));
        // La invitación es suya y está pendiente
        Invitacion invitacion = invitacionParaLuis();
        when(invitaciones.findByIdAndCorreoInvitadoAndEstado(INVITACION, CORREO_LUIS, EstadoInvitacion.PENDIENTE)).thenReturn(Optional.of(invitacion));

        // Rechaza
        servicio.rechazar(LUIS, INVITACION);

        // Quedó rechazada
        assertThat(invitacion.getEstado()).isEqualTo(EstadoInvitacion.RECHAZADA);
        // No se creó ninguna membresía
        verify(membresias, never()).save(any(MembresiaGrupo.class));
    }
}
