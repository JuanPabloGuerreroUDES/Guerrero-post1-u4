package com.universidad.compras.notificacion;

import com.universidad.compras.modelo.Solicitud;

/** Registra en el log de auditoría cada cambio de estado de una solicitud. */
public class NotificadorAuditoria implements ObservadorEstadoSolicitud {

    @Override
    public void onCambioEstado(Solicitud solicitud, String estadoAnterior) {
        ClientesNotificacion.registrarAuditoria(
                solicitud.getId(), solicitud.getEstado(), "Transición " + estadoAnterior + " -> " + solicitud.getEstado());
    }
}
