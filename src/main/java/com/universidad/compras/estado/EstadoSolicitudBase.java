package com.universidad.compras.estado;

/**
 * Por defecto, ninguna operación es válida en un estado: cada subclase
 * concreta sobrescribe únicamente las operaciones que sí puede resolver
 * desde su estado. Así, agregar un estado nuevo o cambiar sus reglas de
 * transición es una clase nueva o un método sobrescrito, no un if/else
 * adicional en un método compartido.
 */
public abstract class EstadoSolicitudBase implements EstadoSolicitud {

    @Override
    public String aprobar(ContextoSolicitud contexto) {
        return operacionInvalida("aprobar");
    }

    @Override
    public String rechazar(ContextoSolicitud contexto) {
        return operacionInvalida("rechazar");
    }

    @Override
    public String ejecutar(ContextoSolicitud contexto) {
        return operacionInvalida("ejecutar");
    }

    @Override
    public String cancelar(ContextoSolicitud contexto) {
        return operacionInvalida("cancelar");
    }

    private String operacionInvalida(String operacion) {
        return "Error: no se puede " + operacion + " una solicitud en estado " + nombre();
    }
}
