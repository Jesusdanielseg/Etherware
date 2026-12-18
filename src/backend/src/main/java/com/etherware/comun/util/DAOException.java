package com.etherware.comun.util;

/**
 * Error controlado al comunicarse con la base de datos. Evita exponer detalles
 * técnicos al usuario final.
 */
public class DAOException extends RuntimeException {

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
