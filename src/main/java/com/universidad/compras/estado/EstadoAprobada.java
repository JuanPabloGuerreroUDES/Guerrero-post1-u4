package com.universidad.compras.estado;

/** Solicitud aprobada: solo puede ejecutarse (Necesidad 2) o cancelarse antes de contactar al proveedor. */
public class EstadoAprobada extends EstadoSolicitudBase {

    @Override
    public String nombre() {
        return "APROBADA";
    }

    @Override
    public String ejecutar(ContextoSolicitud contexto) {
        contexto.transicionar("EJECUTADA");
        return "Ejecutada";
    }

    @Override
    public String cancelar(ContextoSolicitud contexto) {
        contexto.transicionar("CANCELADA");
        return "Cancelada";
    }
}
