package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;
import org.springframework.stereotype.Service;

/**
 * Implementación de ServicioAprobacion basada en Chain of Responsibility:
 * arma la cadena de niveles (Cumplimiento -> Supervisor -> Gerente ->
 * Director) una sola vez en el constructor. ControladorSolicitudes solo
 * conoce el contrato ServicioAprobacion; no sabe cuántos niveles existen,
 * en qué orden se consultan, ni que hay un nivel adicional para
 * solicitudes internacionales. Agregar, quitar o reordenar un nivel es
 * un cambio local a esta clase.
 */
@Service
public class ServicioAprobacionCadena implements ServicioAprobacion {

    private final NivelAprobacion primerNivel;

    public ServicioAprobacionCadena() {
        NivelAprobacion cumplimientoNormativo = new RevisorCumplimientoNormativo();
        NivelAprobacion supervisor = new SupervisorArea();
        NivelAprobacion gerente = new GerenteArea();
        NivelAprobacion director = new DirectorFinanciero();

        cumplimientoNormativo.setSiguiente(supervisor);
        supervisor.setSiguiente(gerente);
        gerente.setSiguiente(director);

        this.primerNivel = cumplimientoNormativo;
    }

    @Override
    public ResultadoAprobacion evaluar(Solicitud solicitud) {
        return primerNivel.evaluar(solicitud);
    }
}
