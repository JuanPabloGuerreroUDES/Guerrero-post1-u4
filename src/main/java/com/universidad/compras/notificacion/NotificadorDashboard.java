package com.universidad.compras.notificacion;

import com.universidad.compras.modelo.Solicitud;

/** Actualiza el tablero de contabilidad cuando una solicitud cambia de estado. */
public class NotificadorDashboard implements ObservadorEstadoSolicitud {

    @Override
    public void onCambioEstado(Solicitud solicitud, String estadoAnterior) {
        ClientesNotificacion.actualizarDashboardContabilidad(
                solicitud.getId(), solicitud.getEstado(), solicitud.getMonto());
    }
}
