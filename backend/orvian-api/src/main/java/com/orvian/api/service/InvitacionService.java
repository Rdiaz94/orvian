// Paquete de la capa de lógica de negocio
package com.orvian.api.service;

// Tipo para fechas con hora
import java.time.Instant;
// Lista de elementos
import java.util.List;

// Excepción de Spring cuando una restricción de la base de datos se incumple
import org.springframework.dao.DataIntegrityViolationException;
// Anotación que marca la clase como servicio
import org.springframework.stereotype.Service;
// Anotación que ejecuta el método dentro de una transacción
import org.springframework.transaction.annotation.Transactional;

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
// Excepción cuando hay conflicto con datos existentes
import com.orvian.api.exception.ConflictoException;
// Excepción cuando algo no existe
import com.orvian.api.exception.NoEncontradoException;
// Excepción cuando se incumple una regla de negocio
import com.orvian.api.exception.SolicitudInvalidaException;
// Repositorio de invitaciones
import com.orvian.api.repository.InvitacionRepository;
// Repositorio de membresías
import com.orvian.api.repository.MembresiaGrupoRepository;
// Repositorio de usuarios
import com.orvian.api.repository.UsuarioRepository;
// Normalización de correos
import com.orvian.api.util.Correos;

// Invitaciones a grupos: el líder invita y la persona invitada decide si entra
@Service
public class InvitacionService {

    // Máximo de invitaciones pendientes que puede tener un grupo
    private static final int MAXIMO_PENDIENTES = 20;
    // Mensaje único de respuesta: es igual exista o no la cuenta, para no revelar qué correos están registrados
    private static final String MENSAJE_ENVIADA = "Invitación enviada. La persona la verá al iniciar sesión.";

    // Acceso a los datos de las invitaciones
    private final InvitacionRepository invitaciones;
    // Acceso a los datos de las membresías
    private final MembresiaGrupoRepository membresias;
    // Acceso a los datos de los usuarios
    private final UsuarioRepository usuarios;
    // Reglas de acceso a grupos
    private final AccesoGrupo acceso;

    // Spring entrega las dependencias por el constructor
    public InvitacionService(InvitacionRepository invitaciones, MembresiaGrupoRepository membresias, UsuarioRepository usuarios, AccesoGrupo acceso) {
        // Guarda el repositorio de invitaciones
        this.invitaciones = invitaciones;
        // Guarda el repositorio de membresías
        this.membresias = membresias;
        // Guarda el repositorio de usuarios
        this.usuarios = usuarios;
        // Guarda las reglas de acceso
        this.acceso = acceso;
    }

    // Todo el método se ejecuta en una sola transacción
    @Transactional
    // El líder invita a una persona por su correo; responde siempre lo mismo, exista o no la cuenta
    public MensajeResponse invitar(Long usuarioId, Long grupoId, IntegranteRequest datos) {
        // Exige que el usuario sea el líder
        MembresiaGrupo lider = acceso.exigirLider(usuarioId, grupoId);
        // Normaliza el correo para compararlo
        String correo = Correos.normalizar(datos.correo());
        // Indica si esa cuenta ya es integrante del grupo
        boolean yaEsIntegrante = usuarios.findByCorreo(correo).map(usuario -> membresias.existsByGrupoIdAndUsuarioId(grupoId, usuario.getId())).orElse(false);
        // Indica si ya hay una invitación pendiente para ese correo
        boolean yaPendiente = invitaciones.existsByGrupoIdAndCorreoInvitadoAndEstado(grupoId, correo, EstadoInvitacion.PENDIENTE);
        // Solo se crea la invitación si hace falta
        if (!yaEsIntegrante && !yaPendiente) {
            // Limita las invitaciones pendientes para que no se use para enviar en masa
            if (invitaciones.countByGrupoIdAndEstado(grupoId, EstadoInvitacion.PENDIENTE) >= MAXIMO_PENDIENTES) {
                // Rechaza con el motivo
                throw new SolicitudInvalidaException("El grupo ya tiene demasiadas invitaciones pendientes (máximo " + MAXIMO_PENDIENTES + ")");
            }
            // Guarda la invitación como pendiente
            invitaciones.save(new Invitacion(lider.getGrupo(), correo, lider.getUsuario()));
        }
        // La respuesta es la misma en todos los casos
        return new MensajeResponse(MENSAJE_ENVIADA);
    }

    // Consulta de solo lectura
    @Transactional(readOnly = true)
    // El líder ve las invitaciones pendientes de su grupo
    public List<InvitacionEnviadaResponse> listarEnviadas(Long usuarioId, Long grupoId) {
        // Exige que el usuario sea el líder
        acceso.exigirLider(usuarioId, grupoId);
        // Devuelve las pendientes, de la más reciente a la más antigua
        return invitaciones.findByGrupoIdAndEstadoOrderByFechaCreacionDesc(grupoId, EstadoInvitacion.PENDIENTE).stream().map(InvitacionEnviadaResponse::desde).toList();
    }

    // Todo el método se ejecuta en una sola transacción
    @Transactional
    // El líder cancela una invitación que todavía no tuvo respuesta
    public void cancelar(Long usuarioId, Long grupoId, Long invitacionId) {
        // Exige que el usuario sea el líder
        acceso.exigirLider(usuarioId, grupoId);
        // Busca la invitación dentro de ese grupo y todavía pendiente
        Invitacion invitacion = invitaciones.findByIdAndGrupoIdAndEstado(invitacionId, grupoId, EstadoInvitacion.PENDIENTE)
                .orElseThrow(() -> new NoEncontradoException("Invitación no encontrada"));
        // Marca la invitación como cancelada
        invitacion.responder(EstadoInvitacion.CANCELADA, Instant.now());
    }

    // Consulta de solo lectura
    @Transactional(readOnly = true)
    // La persona ve las invitaciones pendientes dirigidas a su correo
    public List<InvitacionRecibidaResponse> listarRecibidas(Long usuarioId) {
        // Busca a la persona para conocer su correo
        Usuario usuario = buscarUsuario(usuarioId);
        // Devuelve las pendientes, de la más reciente a la más antigua
        return invitaciones.findByCorreoInvitadoAndEstadoOrderByFechaCreacionDesc(usuario.getCorreo(), EstadoInvitacion.PENDIENTE).stream().map(InvitacionRecibidaResponse::desde).toList();
    }

    // Todo el método se ejecuta en una sola transacción
    @Transactional
    // La persona acepta una invitación y entra al grupo como miembro
    public GrupoResponse aceptar(Long usuarioId, Long invitacionId) {
        // Busca a la persona
        Usuario usuario = buscarUsuario(usuarioId);
        // Busca la invitación dirigida a ella; una ajena responde como si no existiera
        Invitacion invitacion = buscarPropia(usuario, invitacionId);
        // Grupo al que se invitó
        Grupo grupo = invitacion.getGrupo();
        // Si todavía no es integrante, se la agrega como miembro
        if (!membresias.existsByGrupoIdAndUsuarioId(grupo.getId(), usuarioId)) {
            // Intenta guardar la membresía
            try {
                // Guarda a la persona como miembro
                membresias.save(new MembresiaGrupo(grupo, usuario, RolGrupo.MIEMBRO));
            // Si dos aceptaciones simultáneas chocan, la restricción única de la base de datos lo detecta
            } catch (DataIntegrityViolationException error) {
                // Se informa como conflicto
                throw new ConflictoException("Ya perteneces a este grupo");
            }
        }
        // Marca la invitación como aceptada
        invitacion.responder(EstadoInvitacion.ACEPTADA, Instant.now());
        // Devuelve el grupo con el papel de miembro
        return GrupoResponse.desde(grupo, RolGrupo.MIEMBRO);
    }

    // Todo el método se ejecuta en una sola transacción
    @Transactional
    // La persona rechaza una invitación
    public void rechazar(Long usuarioId, Long invitacionId) {
        // Busca a la persona
        Usuario usuario = buscarUsuario(usuarioId);
        // Marca la invitación dirigida a ella como rechazada
        buscarPropia(usuario, invitacionId).responder(EstadoInvitacion.RECHAZADA, Instant.now());
    }

    // Busca una invitación pendiente dirigida a la persona; si no es suya, responde como si no existiera
    private Invitacion buscarPropia(Usuario usuario, Long invitacionId) {
        // Consulta por identificador, correo y estado
        return invitaciones.findByIdAndCorreoInvitadoAndEstado(invitacionId, usuario.getCorreo(), EstadoInvitacion.PENDIENTE)
                .orElseThrow(() -> new NoEncontradoException("Invitación no encontrada"));
    }

    // Busca al usuario del token; si ya no existe, el token deja de ser útil
    private Usuario buscarUsuario(Long usuarioId) {
        // Consulta por identificador
        return usuarios.findById(usuarioId).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado"));
    }
}
