package com.universidad.compras.estado;

/** Estado inicial de toda solicitud: puede aprobarse, rechazarse o cancelarse; aún no puede ejecutarse. */
public class EstadoPendiente extends EstadoSolicitudBase {

    @Override
    public String nombre() {
        return "PENDIENTE";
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
