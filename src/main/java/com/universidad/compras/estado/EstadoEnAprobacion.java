package com.universidad.compras.estado;

/** Solicitud actualmente recorriendo la cadena de niveles de aprobación (Necesidad 1). */
public class EstadoEnAprobacion extends EstadoSolicitudBase {

    @Override
    public String nombre() {
        return "EN_APROBACION";
    }

    @Override
    public String aprobar(ContextoSolicitud contexto) {
        contexto.transicionar("APROBADA");
        return "Aprobada";
    }

    @Override
    public String rechazar(ContextoSolicitud contexto) {
        contexto.transicionar("RECHAZADA");
        return "Rechazada";
    }

    @Override
    public String cancelar(ContextoSolicitud contexto) {
        contexto.transicionar("CANCELADA");
        return "Cancelada";
    }
}
