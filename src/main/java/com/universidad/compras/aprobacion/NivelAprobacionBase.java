package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;

/**
 * Implementa el mecanismo común de la cadena: si el nivel concreto
 * puede resolver la solicitud, la resuelve y registra su nombre como
 * nivelResolutor; si no, delega al siguiente eslabón sin que ninguna
 * de las dos partes conozca el resto de la cadena.
 */
public abstract class NivelAprobacionBase implements NivelAprobacion {

    private NivelAprobacion siguiente;

    @Override
    public void setSiguiente(NivelAprobacion siguiente) {
        this.siguiente = siguiente;
    }

    @Override
    public final ResultadoAprobacion evaluar(Solicitud solicitud) {
        if (puedeResolver(solicitud)) {
            ResultadoAprobacion resultado = resolver(solicitud);
            solicitud.setNivelResolutor(resultado.getNivelResolutor());
            return resultado;
        }
        return delegar(solicitud);
    }

    private ResultadoAprobacion delegar(Solicitud solicitud) {
        if (siguiente != null) {
            return siguiente.evaluar(solicitud);
        }
        return new ResultadoAprobacion(false, null,
                "Ningún nivel de aprobación configurado pudo resolver la solicitud");
    }

    /** ¿Este nivel tiene autoridad para tomar una decisión final sobre la solicitud? */
    protected abstract boolean puedeResolver(Solicitud solicitud);

    /** Resuelve la solicitud (aprobándola o rechazándola) dentro de la autoridad de este nivel. */
    protected abstract ResultadoAprobacion resolver(Solicitud solicitud);
}
