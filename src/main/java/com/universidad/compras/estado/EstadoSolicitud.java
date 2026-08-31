package com.universidad.compras.estado;

/**
 * Representa el estado actual de una Solicitud y decide, según ese
 * estado, qué operaciones son válidas y a qué estado se transiciona
 * cuando lo son. ContextoSolicitud siempre delega en la implementación
 * concreta correspondiente al Solicitud.getEstado() vigente.
 */
public interface EstadoSolicitud {
    String nombre();

    String aprobar(ContextoSolicitud contexto);

    String rechazar(ContextoSolicitud contexto);

    String ejecutar(ContextoSolicitud contexto);

    String cancelar(ContextoSolicitud contexto);
}
