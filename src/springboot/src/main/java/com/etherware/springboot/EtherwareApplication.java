package com.etherware.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del módulo REST de Fresitas construido con Spring Boot.
 */
@SpringBootApplication
public class EtherwareApplication {

    public static void main(String[] args) {
        SpringApplication.run(EtherwareApplication.class, args);
    }
}
