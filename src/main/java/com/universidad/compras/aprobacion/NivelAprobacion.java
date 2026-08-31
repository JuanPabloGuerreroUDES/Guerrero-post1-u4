package com.universidad.compras.aprobacion;

import com.universidad.compras.modelo.Solicitud;

/**
 * Un eslabón de la cadena de aprobación. Cada nivel decide, con la
 * solicitud recibida, si está dentro de su autoridad (y la resuelve)
 * o si debe delegarla al siguiente eslabón encadenado.
 */
public interface NivelAprobacion {
    void setSiguiente(NivelAprobacion siguiente);

    ResultadoAprobacion evaluar(Solicitud solicitud);
}
