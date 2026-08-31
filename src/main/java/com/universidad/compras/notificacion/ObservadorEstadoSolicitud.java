package com.universidad.compras.notificacion;

import com.universidad.compras.modelo.Solicitud;

/**
 * Reacción independiente ante un cambio de estado de una Solicitud.
 * Quien cambia el estado no conoce estas implementaciones: solo dispara
 * la notificación a través de NotificadorCambioEstado.
 */
public interface ObservadorEstadoSolicitud {
    void onCambioEstado(Solicitud solicitud, String estadoAnterior);
}
