package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;

/** Último eslabón de la cadena: resuelve cualquier monto, sin límite superior. */
public class DirectorFinanciero extends NivelAprobacionBase {

    @Override
    protected boolean puedeResolver(Solicitud solicitud) {
        return true;
    }

    @Override
    protected ResultadoAprobacion resolver(Solicitud solicitud) {
        return new ResultadoAprobacion(true, "Director Financiero",
                "Aprobada por el Director Financiero: sin límite superior de autoridad");
    }
}
