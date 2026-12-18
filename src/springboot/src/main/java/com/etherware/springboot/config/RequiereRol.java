package com.etherware.springboot.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Restringe un controlador o una operación a los roles internos indicados.
 * Los identificadores corresponden a la tabla roles: 1 Administrador, 2 Bodega,
 * 3 Coordinador, 4 Vendedor y 5 Repartidor.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiereRol {
    int[] value();
}
