package com.etherware.seguridad.modelo;

/**
 * Roles internos definidos en la semilla de la base de datos. El cliente del
 * catálogo público no es un usuario autenticado.
 */
public enum RolSistema {

    ADMINISTRADOR(1, "Administrador General"),
    BODEGA(2, "Encargado de Bodega"),
    COORDINADOR(3, "Coordinador Logístico"),
    VENDEDOR(4, "Vendedor"),
    REPARTIDOR(5, "Repartidor");

    private final int idRol;
    private final String nombre;

    RolSistema(int idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }

    public int getIdRol() {
        return idRol;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Busca el rol por su identificador numérico.
     */
    public static RolSistema desdeId(int idRol) {
        for (RolSistema rol : values()) {
            if (rol.idRol == idRol) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol no válido: " + idRol);
    }
}
