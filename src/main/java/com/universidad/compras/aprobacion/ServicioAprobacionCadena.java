package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;
import com.universidad.compras.notificacion.NotificadorCambioEstado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementación de ServicioAprobacion basada en Chain of Responsibility:
 * arma la cadena de niveles (Cumplimiento -> Supervisor -> Gerente ->
 * Director) una sola vez en el constructor. ControladorSolicitudes solo
 * conoce el contrato ServicioAprobacion; no sabe cuántos niveles existen,
 * en qué orden se consultan, ni que hay un nivel adicional para
 * solicitudes internacionales. Agregar, quitar o reordenar un nivel es
 * un cambio local a esta clase.
 *
 * Es también el punto donde la solicitud cambia de estado (APROBADA o
 * RECHAZADA) según el resultado de la cadena: desde aquí se dispara el
 * NotificadorCambioEstado (Necesidad 3), sin que ningún nivel de la
 * cadena conozca los observadores.
 */
@Service
public class ServicioAprobacionCadena implements ServicioAprobacion {

    private final NivelAprobacion primerNivel;
    private final NotificadorCambioEstado notificador;

    public ServicioAprobacionCadena() {
        this(new NotificadorCambioEstado());
    }

    @Autowired
    public ServicioAprobacionCadena(NotificadorCambioEstado notificador) {
        NivelAprobacion cumplimientoNormativo = new RevisorCumplimientoNormativo();
        NivelAprobacion supervisor = new SupervisorArea();
        NivelAprobacion gerente = new GerenteArea();
        NivelAprobacion director = new DirectorFinanciero();

        cumplimientoNormativo.setSiguiente(supervisor);
        supervisor.setSiguiente(gerente);
        gerente.setSiguiente(director);

        this.primerNivel = cumplimientoNormativo;
        this.notificador = notificador;
    }

    @Override
    public ResultadoAprobacion evaluar(Solicitud solicitud) {
        String estadoAnterior = solicitud.getEstado();
        ResultadoAprobacion resultado = primerNivel.evaluar(solicitud);

        solicitud.setEstado(resultado.isAprobada() ? "APROBADA" : "RECHAZADA");
        notificador.notificar(solicitud, estadoAnterior);

        return resultado;
    }
}
