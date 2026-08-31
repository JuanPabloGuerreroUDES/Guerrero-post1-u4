package com.universidad.compras.notificacion;

import com.universidad.compras.modelo.Solicitud;

/** Envía un correo de aviso al solicitante cuando su solicitud cambia de estado. */
public class NotificadorCorreo implements ObservadorEstadoSolicitud {

    @Override
    public void onCambioEstado(Solicitud solicitud, String estadoAnterior) {
        ClientesNotificacion.enviarCorreo(
                solicitud.getSolicitanteEmail(),
                "Actualización de tu solicitud " + solicitud.getId(),
                "Tu solicitud pasó de " + estadoAnterior + " a " + solicitud.getEstado());
    }
}
