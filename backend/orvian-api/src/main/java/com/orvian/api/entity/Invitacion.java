// Paquete de las entidades
package com.orvian.api.entity;

// Tipo para guardar fechas con hora
import java.time.Instant;

// Anotación que define una columna
import jakarta.persistence.Column;
// Anotación que marca la clase como entidad
import jakarta.persistence.Entity;
// Tipo de almacenamiento de las enumeraciones
import jakarta.persistence.EnumType;
// Anotación para guardar una enumeración
import jakarta.persistence.Enumerated;
// Estrategia de carga de las relaciones
import jakarta.persistence.FetchType;
// Anotación que define un índice
import jakarta.persistence.Index;
// Anotación que define la columna de una relación
import jakarta.persistence.JoinColumn;
// Anotación de relación muchos a uno
import jakarta.persistence.ManyToOne;
// Anotación que define el nombre de la tabla
import jakarta.persistence.Table;

// Anotación que rellena la fecha automáticamente al crear
import org.hibernate.annotations.CreationTimestamp;

// Invitación de un líder para que una persona entre a su grupo; la persona decide si acepta
@Entity
// Tabla invitaciones_grupo, con índices para las dos búsquedas más frecuentes
@Table(name = "invitaciones_grupo", indexes = {
        @Index(name = "idx_invitacion_correo_estado", columnList = "correo_invitado, estado"),
        @Index(name = "idx_invitacion_grupo_estado", columnList = "grupo_id, estado")})
public class Invitacion extends EntidadBase {

    // Grupo al que se invita
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grupo_id", nullable = false)
    private Grupo grupo;

    // Correo de la persona invitada, normalizado; se guarda como texto para no revelar si tiene cuenta
    @Column(name = "correo_invitado", nullable = false, length = 150)
    private String correoInvitado;

    // Líder que envió la invitación
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invitado_por_id", nullable = false)
    private Usuario invitadoPor;

    // Estado actual de la invitación
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoInvitacion estado = EstadoInvitacion.PENDIENTE;

    // Momento en que se envió, asignado automáticamente
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaCreacion;

    // Momento en que se aceptó, rechazó o canceló
    private Instant fechaRespuesta;

    // Constructor sin argumentos que exige JPA
    protected Invitacion() {
    }

    // Crea una invitación pendiente
    public Invitacion(Grupo grupo, String correoInvitado, Usuario invitadoPor) {
        // Guarda el grupo
        this.grupo = grupo;
        // Guarda el correo normalizado
        this.correoInvitado = correoInvitado;
        // Guarda quién invitó
        this.invitadoPor = invitadoPor;
    }

    // Cierra la invitación con un estado final y deja constancia del momento
    public void responder(EstadoInvitacion nuevoEstado, Instant momento) {
        // Guarda el estado final
        this.estado = nuevoEstado;
        // Guarda el momento de la respuesta
        this.fechaRespuesta = momento;
    }

    // Devuelve el grupo
    public Grupo getGrupo() {
        // Retorna el grupo
        return grupo;
    }

    // Devuelve el correo invitado
    public String getCorreoInvitado() {
        // Retorna el correo
        return correoInvitado;
    }

    // Devuelve quién invitó
    public Usuario getInvitadoPor() {
        // Retorna al líder
        return invitadoPor;
    }

    // Devuelve el estado
    public EstadoInvitacion getEstado() {
        // Retorna el estado
        return estado;
    }

    // Devuelve la fecha de envío
    public Instant getFechaCreacion() {
        // Retorna la fecha
        return fechaCreacion;
    }

    // Devuelve la fecha de respuesta
    public Instant getFechaRespuesta() {
        // Retorna la fecha
        return fechaRespuesta;
    }
}
