package com.universidad.compras.estado;

/** Estado terminal: una solicitud rechazada no admite ninguna operación adicional. */
public class EstadoRechazada extends EstadoSolicitudBase {

    @Override
    public String nombre() {
        return "RECHAZADA";
    }
}
