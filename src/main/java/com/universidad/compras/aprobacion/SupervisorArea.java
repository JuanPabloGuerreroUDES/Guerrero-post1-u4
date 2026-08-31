package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;

/** Aprueba solicitudes de hasta $2.000.000; el resto lo delega al siguiente nivel. */
public class SupervisorArea extends NivelAprobacionBase {

    private static final double TOPE_AUTORIDAD = 2_000_000d;

    @Override
    protected boolean puedeResolver(Solicitud solicitud) {
        return solicitud.getMonto() <= TOPE_AUTORIDAD;
    }

    @Override
    protected ResultadoAprobacion resolver(Solicitud solicitud) {
        return new ResultadoAprobacion(true, "Supervisor de Área",
                "Aprobada por el Supervisor de Área: monto dentro de su autoridad ($" + TOPE_AUTORIDAD + ")");
    }
}
