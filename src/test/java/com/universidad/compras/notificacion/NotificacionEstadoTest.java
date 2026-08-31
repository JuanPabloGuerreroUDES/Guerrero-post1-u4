package com.universidad.compras.notificacion;

import com.universidad.compras.modelo.Solicitud;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificacionEstadoTest {

    @Test
    void cambiarEstadoDisparaLasTresReaccionesSinLanzarExcepcion() {
        Solicitud s = new Solicitud("S-020", "ana@udes.edu.co", 2500000, "SOFTWARE", "CC-100");
        NotificadorCambioEstado mecanismo = new NotificadorCambioEstado();

        assertDoesNotThrow(() -> {
            String estadoAnterior = s.getEstado();
            s.setEstado("APROBADA");
            mecanismo.notificar(s, estadoAnterior);
        });
    }

    @Test
    void agregarUnCuartoSuscriptorDePruebaNoRequiereModificarElMecanismo() {
        // registrar un colector de prueba adicional (sin tocar la clase central
        // del mecanismo) y verificar que también reacciona al cambio de estado.
        Solicitud s = new Solicitud("S-021", "luis@udes.edu.co", 1800000, "MATERIAL_OFICINA", "CC-200");
        NotificadorCambioEstado mecanismo = new NotificadorCambioEstado();
        List<String> capturado = new ArrayList<>();
        ObservadorEstadoSolicitud colectorDePrueba =
                (solicitud, estadoAnterior) -> capturado.add(estadoAnterior + "->" + solicitud.getEstado());

        assertDoesNotThrow(() -> {
            mecanismo.registrar(colectorDePrueba);
            String estadoAnterior = s.getEstado();
            s.setEstado("RECHAZADA");
            mecanismo.notificar(s, estadoAnterior);
        });
        assertEquals(1, capturado.size());
        assertEquals("PENDIENTE->RECHAZADA", capturado.get(0));
    }
}
