package com.etherware.springboot.util;

/** Normaliza identificadores numéricos recibidos por los controladores REST. */
public final class Parametros {

    private Parametros() {
    }

    /** Exige un identificador entero positivo. */
    public static int idRequerido(Integer id, String campo) {
        if (id == null) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return Validador.enteroPositivo(String.valueOf(id), campo);
    }

    /** Convierte un identificador opcional en entero positivo o null. */
    public static Integer idOpcional(Integer id, String campo) {
        if (id == null) {
            return null;
        }
        return Validador.enteroPositivo(String.valueOf(id), campo);
    }
}
