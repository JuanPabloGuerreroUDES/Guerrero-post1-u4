package com.universidad.compras.ejecucion;

/**
 * Una operación de ejecución sobre una solicitud aprobada, encapsulada
 * como un objeto ejecutable y deshacible de forma independiente
 * (patrón Command). Cada implementación sabe cómo revertirse a sí misma
 * sin que el ejecutor conozca los detalles del servicio de bajo nivel
 * que invoca.
 */
public interface OperacionEjecucion {
    void ejecutar();

    void deshacer();

    String getDescripcion();
}
