package com.universidad.compras.estado;

import com.universidad.compras.modelo.Solicitud;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Envuelve una Solicitud y delega cada operación (aprobar, rechazar,
 * ejecutar, cancelar) al EstadoSolicitud correspondiente a su
 * Solicitud.getEstado() vigente. El estado se recalcula en cada llamada,
 * así que una transición aplicada por una operación queda inmediatamente
 * activa para la siguiente.
 */
public class ContextoSolicitud {

    private static final Map<String, Supplier<EstadoSolicitud>> ESTADOS = Map.of(
            "PENDIENTE", EstadoPendiente::new,
            "EN_APROBACION", EstadoEnAprobacion::new,
            "APROBADA", EstadoAprobada::new,
            "RECHAZADA", EstadoRechazada::new,
            "EJECUTADA", EstadoEjecutada::new,
            "CANCELADA", EstadoCancelada::new
    );

    private final Solicitud solicitud;

    public ContextoSolicitud(Solicitud solicitud) {
        this.solicitud = solicitud;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public String aprobar() {
        return estadoActual().aprobar(this);
    }

    public String rechazar() {
        return estadoActual().rechazar(this);
    }

    public String ejecutar() {
        return estadoActual().ejecutar(this);
    }

    public String cancelar() {
        return estadoActual().cancelar(this);
    }

    /** Invocado únicamente por los EstadoSolicitud del propio paquete al resolver una operación válida. */
    void transicionar(String nuevoEstado) {
        solicitud.setEstado(nuevoEstado);
    }

    private EstadoSolicitud estadoActual() {
        Supplier<EstadoSolicitud> fabrica = ESTADOS.get(solicitud.getEstado());
        if (fabrica == null) {
            throw new IllegalStateException("Estado desconocido: " + solicitud.getEstado());
        }
        return fabrica.get();
    }
}
