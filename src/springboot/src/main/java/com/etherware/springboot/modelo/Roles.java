package com.etherware.springboot.modelo;

/**
 * Nombres de los roles internos del sistema.
 */
public final class Roles {

    private Roles() {
    }

    public static String nombre(Integer idRol) {
        if (idRol == null) {
            return "";
        }
        return switch (idRol) {
            case 1 -> "Administrador General";
            case 2 -> "Encargado de Bodega";
            case 3 -> "Coordinador Logístico";
            case 4 -> "Vendedor";
            case 5 -> "Repartidor";
            default -> "Rol " + idRol;
        };
    }

    public static Integer validar(Integer idRol) {
        if (idRol == null || idRol < 1 || idRol > 5) {
            throw new IllegalArgumentException("El rol seleccionado no es válido.");
        }
        return idRol;
    }
}
