package com.etherware.springboot.servicio;

import com.etherware.springboot.dto.Peticiones.LeadContacto;
import com.etherware.springboot.dto.Peticiones.LeadGuardar;
import com.etherware.springboot.modelo.Lead;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.LeadRepositorio;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.util.EnlaceWhatsApp;
import com.etherware.springboot.util.Validador;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestiona el CRM de leads, su segmentación y el contacto por WhatsApp.
 */
@Service
public class CrmServicio {

    private final LeadRepositorio leadRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public CrmServicio(LeadRepositorio leadRepositorio,
            UsuarioRepositorio usuarioRepositorio) {
        this.leadRepositorio = leadRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /** Lista leads aplicando filtros de texto, zona, temperatura y estado. */
    @Transactional(readOnly = true)
    public List<Lead> listar(String q, String zona, String temperatura, String estado) {
        List<Lead> leads = leadRepositorio.findAllByOrderByFechaCreacionDescIdLeadDesc();
        String texto = q == null ? "" : q.trim().toLowerCase();
        Map<Integer, Usuario> usuarios = usuarioRepositorio.findAll().stream()
                .collect(Collectors.toMap(Usuario::getIdUsuario, Function.identity()));
        for (Lead lead : leads) {
            Usuario creador = usuarios.get(lead.getIdUsuario());
            lead.setNombreUsuario(creador == null ? "Sin usuario" : creador.getNombre());
        }
        return leads.stream()
                .filter(l -> texto.isEmpty()
                        || contiene(l.getNombre(), texto)
                        || contiene(l.getTelefono(), texto)
                        || contiene(l.getOrigen(), texto))
                .filter(l -> zona == null || zona.isBlank() || zona.equals(l.getZona()))
                .filter(l -> temperatura == null || temperatura.isBlank()
                        || temperatura.equals(l.getTemperatura()))
                .filter(l -> estado == null || estado.isBlank() || estado.equals(l.getEstado()))
                .toList();
    }

    private static boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    /** Crea o actualiza un lead, normalizando y validando su teléfono. */
    @Transactional
    public Lead guardar(LeadGuardar peticion, Usuario actor) {
        boolean editando = peticion.idLead() != null;
        Lead lead;
        if (editando) {
            lead = leadRepositorio.findById(peticion.idLead())
                    .orElseThrow(() -> new IllegalArgumentException("El lead solicitado no existe."));
        } else {
            lead = new Lead();
        }
        String nombre = Validador.nombrePersona(peticion.nombre(), "nombre");
        String telefono = Validador.telefono(peticion.telefono(), "teléfono");
        String origen = Validador.requerido(peticion.origen(), "origen", 30);
        String zona = Validador.opcionOpcional(peticion.zona(), "zona", "NORTE", "CENTRO", "SUR");
        String temperatura = Validador.opcionOpcional(peticion.temperatura(), "temperatura",
                "FRIO", "TIBIO", "CALIENTE");
        String estado = Validador.opcion(
                peticion.estado() == null || peticion.estado().isBlank() ? "NUEVO" : peticion.estado(),
                "estado", "NUEVO", "CONTACTADO", "CONVERTIDO", "DESCARTADO");
        if (leadRepositorio.existsByTelefonoAndIdLeadNot(telefono,
                editando ? lead.getIdLead() : -1)) {
            throw new IllegalArgumentException(
                    "Ya existe un lead registrado con ese número de teléfono.");
        }
        lead.setNombre(nombre);
        lead.setTelefono(telefono);
        lead.setOrigen(origen);
        lead.setZona(zona);
        lead.setTemperatura(temperatura);
        lead.setEstado(estado);
        if (!editando) {
            lead.setIdUsuario(actor.getIdUsuario());
        }
        lead.setIdUsuarioActualizacion(actor.getIdUsuario());
        return leadRepositorio.save(lead);
    }

    /** Elimina un lead existente. */
    @Transactional
    public void eliminar(Integer idLead) {
        Lead lead = leadRepositorio.findById(idLead)
                .orElseThrow(() -> new IllegalArgumentException("El lead solicitado no existe."));
        leadRepositorio.delete(lead);
    }

    /** Registra la fecha de último contacto y construye el enlace de WhatsApp. */
    @Transactional
    public String contactar(LeadContacto peticion, Usuario actor) {
        Lead lead = leadRepositorio.findById(peticion.idLead())
                .orElseThrow(() -> new IllegalArgumentException("El lead solicitado no existe."));
        String mensaje = Validador.requerido(peticion.mensaje(), "mensaje", 1000);
        lead.setUltimoContacto(LocalDateTime.now());
        lead.setIdUsuarioActualizacion(actor.getIdUsuario());
        leadRepositorio.save(lead);
        return EnlaceWhatsApp.construir(lead.getTelefono(), mensaje);
    }
}
