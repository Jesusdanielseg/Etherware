package com.etherware.springboot.controlador;

import com.etherware.springboot.config.RequiereRol;
import com.etherware.springboot.dto.Peticiones.LeadContacto;
import com.etherware.springboot.dto.Peticiones.LeadGuardar;
import com.etherware.springboot.dto.Respuestas.ContactoResponse;
import com.etherware.springboot.dto.Respuestas.Mensaje;
import com.etherware.springboot.modelo.Lead;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.servicio.CrmServicio;
import com.etherware.springboot.util.Parametros;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Gestión de leads, segmentación y contacto por WhatsApp para Administrador y Vendedor. */
@RestController
@RequestMapping("/api/crm/leads")
@RequiereRol({1, 4})
public class CrmControlador {

    private final CrmServicio crmServicio;

    public CrmControlador(CrmServicio crmServicio) {
        this.crmServicio = crmServicio;
    }

    @GetMapping
    public List<Lead> listar(@RequestParam(required = false) String q,
            @RequestParam(required = false) String zona,
            @RequestParam(required = false) String temperatura,
            @RequestParam(required = false) String estado) {
        return crmServicio.listar(q, zona, temperatura, estado);
    }

    @PostMapping
    public Lead guardar(@RequestBody LeadGuardar peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return crmServicio.guardar(peticion, actor);
    }

    @DeleteMapping("/{id}")
    public Mensaje eliminar(@PathVariable Integer id) {
        crmServicio.eliminar(Parametros.idRequerido(id, "lead"));
        return new Mensaje("Lead eliminado correctamente.");
    }

    @PostMapping("/contactar")
    public ContactoResponse contactar(@RequestBody LeadContacto peticion,
            @RequestAttribute("usuarioActual") Usuario actor) {
        return new ContactoResponse(crmServicio.contactar(peticion, actor));
    }
}
