package com.universidad.compras.ejecucion;

import com.universidad.compras.modelo.Solicitud;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Invocador del patrón Command: ejecuta OperacionEjecucion sobre una
 * solicitud y conserva, por solicitud, el historial ordenado de todas
 * las operaciones ejecutadas (no solo la última) para que puedan
 * inspeccionarse después. Deshacer actúa solo sobre la última operación
 * ejecutada, de forma independiente de las anteriores: cada comando sabe
 * revertirse a sí mismo sin afectar a los demás.
 */
@Service
public class EjecutorSolicitud {

    private final Map<String, List<OperacionEjecucion>> historialPorSolicitud = new HashMap<>();

    public void ejecutarOperacion(Solicitud solicitud, OperacionEjecucion operacion) {
        operacion.ejecutar();
        historialPorSolicitud
                .computeIfAbsent(solicitud.getId(), id -> new ArrayList<>())
                .add(operacion);
    }

    public void deshacerUltima(Solicitud solicitud) {
        List<OperacionEjecucion> historial = historialPorSolicitud.get(solicitud.getId());
        if (historial == null || historial.isEmpty()) {
            throw new IllegalStateException("No hay operaciones para deshacer en la solicitud " + solicitud.getId());
        }
        OperacionEjecucion ultima = historial.get(historial.size() - 1);
        ultima.deshacer();
    }

    /** Historial completo, en orden de ejecución, de las operaciones realizadas sobre la solicitud. */
    public List<OperacionEjecucion> historial(Solicitud solicitud) {
        return Collections.unmodifiableList(
                historialPorSolicitud.getOrDefault(solicitud.getId(), List.of()));
    }

    /**
     * Ejecuta las dos operaciones de la Necesidad 2 (reservar presupuesto y
     * generar orden de compra) sobre una solicitud aprobada y la deja en
     * estado EJECUTADA.
     */
    public void ejecutarReservaYOrden(Solicitud solicitud, PresupuestoService presupuestoService,
                                       OrdenCompraService ordenCompraService, String proveedor) {
        ejecutarOperacion(solicitud,
                new ReservarPresupuestoCommand(presupuestoService, solicitud.getCentroCosto(), solicitud.getMonto()));
        ejecutarOperacion(solicitud,
                new GenerarOrdenCompraCommand(ordenCompraService, solicitud.getId(), proveedor));
        solicitud.setEstado("EJECUTADA");
    }
}
