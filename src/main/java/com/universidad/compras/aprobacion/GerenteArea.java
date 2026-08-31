package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;

/** Aprueba solicitudes de hasta $10.000.000; el resto lo delega al Director Financiero. */
public class GerenteArea extends NivelAprobacionBase {

    private static final double TOPE_AUTORIDAD = 10_000_000d;

    @Override
    protected boolean puedeResolver(Solicitud solicitud) {
        return solicitud.getMonto() <= TOPE_AUTORIDAD;
    }

    @Override
    protected ResultadoAprobacion resolver(Solicitud solicitud) {
        return new ResultadoAprobacion(true, "Gerente de Área",
                "Aprobada por el Gerente de Área: monto dentro de su autoridad ($" + TOPE_AUTORIDAD + ")");
    }
}
