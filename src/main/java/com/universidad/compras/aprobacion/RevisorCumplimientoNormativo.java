package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;

/**
 * Nivel adicional, insertado antes de los niveles por monto: solo tiene
 * autoridad sobre solicitudes de categoría INTERNACIONAL, a las que exige
 * pasar el control de cumplimiento normativo antes de continuar. Para
 * cualquier otra categoría es transparente: delega de inmediato al
 * siguiente nivel sin registrarse como resolutor.
 */
public class RevisorCumplimientoNormativo extends NivelAprobacionBase {

    private static final String CATEGORIA_INTERNACIONAL = "INTERNACIONAL";

    @Override
    protected boolean puedeResolver(Solicitud solicitud) {
        return CATEGORIA_INTERNACIONAL.equals(solicitud.getCategoria());
    }

    @Override
    protected ResultadoAprobacion resolver(Solicitud solicitud) {
        return new ResultadoAprobacion(true, "Revisor de Cumplimiento Normativo",
                "Solicitud internacional aprobada en el control de cumplimiento normativo");
    }
}
