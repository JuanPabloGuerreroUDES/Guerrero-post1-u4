package com.universidad.compras.ejecucion;

/** Comando que reserva presupuesto en un centro de costo y sabe liberarlo si se deshace. */
public class ReservarPresupuestoCommand implements OperacionEjecucion {

    private final PresupuestoService presupuestoService;
    private final String centroCosto;
    private final double monto;
    private boolean reservado = false;

    public ReservarPresupuestoCommand(PresupuestoService presupuestoService, String centroCosto, double monto) {
        this.presupuestoService = presupuestoService;
        this.centroCosto = centroCosto;
        this.monto = monto;
    }

    @Override
    public void ejecutar() {
        presupuestoService.reservar(centroCosto, monto);
        reservado = true;
    }

    @Override
    public void deshacer() {
        if (reservado) {
            presupuestoService.liberar(centroCosto, monto);
            reservado = false;
        }
    }

    @Override
    public String getDescripcion() {
        return "Reserva de presupuesto: $" + monto + " en " + centroCosto;
    }
}
