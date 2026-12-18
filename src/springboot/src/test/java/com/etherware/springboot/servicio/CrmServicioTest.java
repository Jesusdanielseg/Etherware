package com.etherware.springboot.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.etherware.springboot.dto.Peticiones.LeadContacto;
import com.etherware.springboot.dto.Peticiones.LeadGuardar;
import com.etherware.springboot.modelo.Lead;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.LeadRepositorio;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas de las reglas del CRM: validación, unicidad, filtros y contacto WhatsApp.
 */
@ExtendWith(MockitoExtension.class)
class CrmServicioTest {

    @Mock
    private LeadRepositorio leadRepositorio;

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    private CrmServicio servicio;
    private Usuario actor;

    @BeforeEach
    void setUp() {
        servicio = new CrmServicio(leadRepositorio, usuarioRepositorio);
        actor = new Usuario();
        actor.setIdUsuario(4);
        actor.setIdRol(4);
        actor.setNombre("Valentina Vendedora");
    }

    @Test
    void creaLeadConDatosNormalizadosYEstadoPorDefecto() {
        when(leadRepositorio.existsByTelefonoAndIdLeadNot("3001234567", -1)).thenReturn(false);
        when(leadRepositorio.save(any(Lead.class))).thenAnswer(inv -> inv.getArgument(0));

        Lead creado = servicio.guardar(
                new LeadGuardar(null, "  Laura Gómez ", "300 123 4567", "Instagram", "NORTE", "TIBIO", ""),
                actor);

        assertEquals("Laura Gómez", creado.getNombre());
        assertEquals("3001234567", creado.getTelefono());
        assertEquals("NORTE", creado.getZona());
        assertEquals("TIBIO", creado.getTemperatura());
        assertEquals("NUEVO", creado.getEstado());
        assertEquals(4, creado.getIdUsuario());
        assertEquals(4, creado.getIdUsuarioActualizacion());
    }

    @Test
    void rechazaTelefonoDuplicadoYActualizacionInexistente() {
        when(leadRepositorio.existsByTelefonoAndIdLeadNot("3001234567", -1)).thenReturn(true);
        IllegalArgumentException duplicado = assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(
                        new LeadGuardar(null, "Laura Gómez", "3001234567", "Feria", "", "", "NUEVO"),
                        actor));
        assertEquals("Ya existe un lead registrado con ese número de teléfono.", duplicado.getMessage());

        when(leadRepositorio.findById(99)).thenReturn(Optional.empty());
        IllegalArgumentException inexistente = assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(
                        new LeadGuardar(99, "Laura Gómez", "3001234568", "Feria", "", "", "NUEVO"),
                        actor));
        assertEquals("El lead solicitado no existe.", inexistente.getMessage());
    }

    @Test
    void actualizaLeadExistenteYValidaOpciones() {
        Lead existente = leadBase(5, 10);
        when(leadRepositorio.findById(5)).thenReturn(Optional.of(existente));
        when(leadRepositorio.existsByTelefonoAndIdLeadNot("3115550101", 5)).thenReturn(false);
        when(leadRepositorio.save(any(Lead.class))).thenAnswer(inv -> inv.getArgument(0));

        Lead actualizado = servicio.guardar(
                new LeadGuardar(5, "Carlos Ruiz", "3115550101", "Referido", "SUR", "CALIENTE", "CONTACTADO"),
                actor);

        assertEquals(5, actualizado.getIdLead());
        assertEquals("Carlos Ruiz", actualizado.getNombre());
        assertEquals("CONTACTADO", actualizado.getEstado());
        assertEquals(10, actualizado.getIdUsuario());
        assertEquals(4, actualizado.getIdUsuarioActualizacion());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(
                        new LeadGuardar(null, "Ana Pérez", "3001112233", "Feria", "OCCIDENTE", "", "NUEVO"),
                        actor));
    }

    @Test
    void listaAplicandoFiltrosYNombreDeUsuario() {
        Usuario creador = new Usuario();
        creador.setIdUsuario(10);
        creador.setNombre("Administrador General");
        Lead tibio = leadBase(1, 10);
        tibio.setNombre("María López");
        tibio.setZona("NORTE");
        tibio.setTemperatura("TIBIO");
        tibio.setEstado("CONTACTADO");
        Lead frio = leadBase(2, 99);
        frio.setNombre("Pedro Ruiz");
        frio.setZona("SUR");
        frio.setTemperatura("FRIO");
        frio.setEstado("NUEVO");
        when(leadRepositorio.findAllByOrderByFechaCreacionDescIdLeadDesc()).thenReturn(List.of(tibio, frio));
        when(usuarioRepositorio.findAll()).thenReturn(List.of(creador));

        List<Lead> resultado = servicio.listar("maría", "NORTE", "TIBIO", "CONTACTADO");

        assertEquals(1, resultado.size());
        assertEquals("Administrador General", resultado.get(0).getNombreUsuario());
        assertEquals("Sin usuario", servicio.listar("pedro", "", "", "").get(0).getNombreUsuario());
    }

    @Test
    void contactarRegistraFechaYGeneraEnlaceWhatsApp() {
        Lead lead = leadBase(7, 10);
        when(leadRepositorio.findById(7)).thenReturn(Optional.of(lead));
        when(leadRepositorio.save(any(Lead.class))).thenAnswer(inv -> inv.getArgument(0));

        String url = servicio.contactar(new LeadContacto(7, "Hola Laura, tenemos fresas disponibles."), actor);

        assertTrue(url.startsWith("https://wa.me/573001234567?text="));
        assertNotNull(lead.getUltimoContacto());
        assertEquals(4, lead.getIdUsuarioActualizacion());
        verify(leadRepositorio).save(lead);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.contactar(new LeadContacto(7, "  "), actor));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.contactar(new LeadContacto(999, "Hola"), actor));
    }

    private Lead leadBase(int idLead, int idUsuario) {
        Lead lead = new Lead();
        lead.setIdLead(idLead);
        lead.setIdUsuario(idUsuario);
        lead.setNombre("Laura Gómez");
        lead.setTelefono("3001234567");
        lead.setOrigen("Instagram");
        lead.setZona("NORTE");
        lead.setTemperatura("TIBIO");
        lead.setEstado("NUEVO");
        return lead;
    }
}
