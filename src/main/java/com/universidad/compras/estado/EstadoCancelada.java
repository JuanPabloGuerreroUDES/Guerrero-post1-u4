package com.universidad.compras.estado;

/** Estado terminal: una solicitud cancelada no admite ninguna operación adicional. */
public class EstadoCancelada extends EstadoSolicitudBase {

    @Override
    public String nombre() {
        return "CANCELADA";
    }
}
