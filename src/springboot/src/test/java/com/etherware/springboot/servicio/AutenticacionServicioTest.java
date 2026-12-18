package com.etherware.springboot.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.etherware.springboot.dto.Peticiones.Login;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.util.HashPassword;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas de autenticación por correo, contraseña y estado de la cuenta.
 */
@ExtendWith(MockitoExtension.class)
class AutenticacionServicioTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    private AutenticacionServicio servicio;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        servicio = new AutenticacionServicio(usuarioRepositorio);
        usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setIdRol(1);
        usuario.setNombre("Administrador General");
        usuario.setEmail("admin@fresitas.local");
        usuario.setContrasenaHash(HashPassword.hashear("ClaveEjemplo2026"));
        usuario.setActivo(true);
    }

    @Test
    void autenticaCredencialesValidas() {
        when(usuarioRepositorio.findByEmailIgnoreCase("admin@fresitas.local"))
                .thenReturn(Optional.of(usuario));

        Usuario resultado = servicio.autenticar(new Login(" Admin@Fresitas.local ", "ClaveEjemplo2026"));

        assertEquals(1, resultado.getIdUsuario());
        assertEquals("/dashboard", servicio.rutaInicio(resultado));
    }

    @Test
    void rechazaContrasenaIncorrectaYUsuarioInexistente() {
        when(usuarioRepositorio.findByEmailIgnoreCase("admin@fresitas.local"))
                .thenReturn(Optional.of(usuario));
        when(usuarioRepositorio.findByEmailIgnoreCase("nadie@fresitas.local"))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar(new Login("admin@fresitas.local", "Incorrecta2026")));
        assertEquals("Correo electrónico o contraseña incorrectos.", error.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar(new Login("nadie@fresitas.local", "ClaveEjemplo2026")));
    }

    @Test
    void rechazaCuentaInactivaDespuesDeVerificarContrasena() {
        usuario.setActivo(false);
        when(usuarioRepositorio.findByEmailIgnoreCase("admin@fresitas.local"))
                .thenReturn(Optional.of(usuario));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar(new Login("admin@fresitas.local", "ClaveEjemplo2026")));
        assertEquals("Tu cuenta está inactiva. Comunícate con el Administrador General.", error.getMessage());
    }

    @Test
    void validaFormatoDeCredencialesAntesDeConsultarRepositorio() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar(new Login("correo-invalido", "ClaveEjemplo2026")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar(new Login("admin@fresitas.local", " ")));
    }

    @Test
    void asignaRutaInicioSegunRol() {
        assertEquals("/dashboard", rutaParaRol(1));
        assertEquals("/inventario", rutaParaRol(2));
        assertEquals("/pedidos", rutaParaRol(3));
        assertEquals("/pedidos", rutaParaRol(4));
        assertEquals("/repartidor", rutaParaRol(5));
        assertEquals("/catalogo", rutaParaRol(99));
    }

    private String rutaParaRol(int idRol) {
        Usuario u = new Usuario();
        u.setIdRol(idRol);
        return servicio.rutaInicio(u);
    }
}
