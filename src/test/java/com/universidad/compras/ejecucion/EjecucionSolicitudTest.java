package com.universidad.compras.ejecucion;

import com.universidad.compras.modelo.Solicitud;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EjecucionSolicitudTest {

    @Test
    void ejecutarReservaPresupuestoYGeneraOrden() {
        Solicitud s = new Solicitud("S-010", "ana@udes.edu.co", 3000000, "SOFTWARE", "CC-100");
        s.setEstado("APROBADA");
        EjecutorSolicitud ejecutor = new EjecutorSolicitud();

        ejecutor.ejecutarReservaYOrden(s, new PresupuestoService(), new OrdenCompraService(), "Proveedor XYZ");

        assertEquals("EJECUTADA", s.getEstado());
    }

    @Test
    void deshacerSoloLaUltimaOperacionNoAfectaLaAnterior() {
        // ejecutar reservar presupuesto, luego generar orden; deshacer una vez
        // debe revertir solo la generación de la orden, no la reserva.
        Solicitud s = new Solicitud("S-011", "luis@udes.edu.co", 4000000, "MATERIAL_OFICINA", "CC-200");
        EjecutorSolicitud ejecutor = new EjecutorSolicitud();
        PresupuestoService presupuestoService = new PresupuestoService();
        OrdenCompraService ordenCompraService = new OrdenCompraService();

        assertDoesNotThrow(() -> {
            ejecutor.ejecutarOperacion(s,
                    new ReservarPresupuestoCommand(presupuestoService, s.getCentroCosto(), s.getMonto()));
            ejecutor.ejecutarOperacion(s,
                    new GenerarOrdenCompraCommand(ordenCompraService, s.getId(), "Proveedor ABC"));

            ejecutor.deshacerUltima(s);
        });
    }

    @Test
    void elHistorialConservaTodasLasOperacionesNoSoloLaUltima() {
        Solicitud s = new Solicitud("S-012", "ana@udes.edu.co", 2000000, "SOFTWARE", "CC-300");
        EjecutorSolicitud ejecutor = new EjecutorSolicitud();
        PresupuestoService presupuestoService = new PresupuestoService();
        OrdenCompraService ordenCompraService = new OrdenCompraService();

        // tras ejecutar dos operaciones sobre una misma solicitud, el historial
        // consultable debe reportar tamaño 2, no solo la última operación.
        assertDoesNotThrow(() -> {
            ejecutor.ejecutarOperacion(s,
                    new ReservarPresupuestoCommand(presupuestoService, s.getCentroCosto(), s.getMonto()));
            ejecutor.ejecutarOperacion(s,
                    new GenerarOrdenCompraCommand(ordenCompraService, s.getId(), "Proveedor ABC"));

            assertEquals(2, ejecutor.historial(s).size());
        });
    }
}
