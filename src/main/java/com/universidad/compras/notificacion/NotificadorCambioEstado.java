package com.universidad.compras.notificacion;

import com.universidad.compras.modelo.Solicitud;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sujeto del patrón Observer: mantiene la lista de reacciones interesadas
 * en los cambios de estado de una Solicitud y las dispara todas cuando
 * alguien invoca notificar(). El código que cambia el estado (Necesidades
 * 1 y 2) solo conoce esta clase, nunca a los observadores concretos;
 * agregar una cuarta reacción es cuestión de registrar un observador más,
 * sin tocar esta clase ni el punto donde cambia el estado.
 */
@Component
public class NotificadorCambioEstado {

    private final List<ObservadorEstadoSolicitud> observadores = new ArrayList<>();

    public NotificadorCambioEstado() {
        registrar(new NotificadorCorreo());
        registrar(new NotificadorDashboard());
        registrar(new NotificadorAuditoria());
    }

    public void registrar(ObservadorEstadoSolicitud observador) {
        observadores.add(observador);
    }

    public void remover(ObservadorEstadoSolicitud observador) {
        observadores.remove(observador);
    }

    public void notificar(Solicitud solicitud, String estadoAnterior) {
        for (ObservadorEstadoSolicitud observador : observadores) {
            observador.onCambioEstado(solicitud, estadoAnterior);
        }
    }
}
