package com.universidad.compras.ejecucion;

/** Comando que genera la orden de compra con el proveedor y sabe cancelarla si se deshace. */
public class GenerarOrdenCompraCommand implements OperacionEjecucion {

    private final OrdenCompraService ordenCompraService;
    private final String solicitudId;
    private final String proveedor;
    private String numeroOrden;

    public GenerarOrdenCompraCommand(OrdenCompraService ordenCompraService, String solicitudId, String proveedor) {
        this.ordenCompraService = ordenCompraService;
        this.solicitudId = solicitudId;
        this.proveedor = proveedor;
    }

    @Override
    public void ejecutar() {
        numeroOrden = ordenCompraService.generar(solicitudId, proveedor);
    }

    @Override
    public void deshacer() {
        if (numeroOrden != null) {
            ordenCompraService.cancelar(numeroOrden);
            numeroOrden = null;
        }
    }

    @Override
    public String getDescripcion() {
        return "Generación de orden de compra para " + proveedor
                + (numeroOrden != null ? " (" + numeroOrden + ")" : "");
    }
}
