# Épica 03 — CRM y clientes potenciales

## Descripción

Registrar y dar seguimiento a los clientes potenciales de Fresitas, segmentarlos según su ubicación e interés y facilitar el primer contacto por WhatsApp.

**Módulo:** M3 CRM/Leads

**Requisitos:** RF-010, RF-011, RF-012

---

## US-CRM-01 — Registrar un lead

**Como** Vendedor o Administrador General

**Quiero** registrar un cliente potencial

**Para** conservar sus datos y darle seguimiento comercial.

**Criterios de aceptación:**

- Se registran nombre completo, teléfono de WhatsApp y origen (Instagram, referido o local).
- El teléfono se valida y no puede duplicarse.
- El lead se crea en estado **Nuevo**.
- Se puede asociar una zona y una temperatura de interés.
- El registro queda disponible para consulta y edición.

**Trazabilidad:** RF-010, US-CRM-01.

---

## US-CRM-02 — Segmentar un lead

**Como** Vendedor

**Quiero** clasificar los leads por zona y temperatura de interés

**Para** priorizar el seguimiento comercial.

**Criterios de aceptación:**

- La zona puede ser Norte, Centro o Sur.
- La temperatura puede ser Frío, Tibio o Caliente.
- Se puede filtrar la lista por zona y temperatura.
- La clasificación puede actualizarse en cualquier momento.
- El cambio queda registrado con usuario y fecha.

**Trazabilidad:** RF-011, US-CRM-02.

---

## US-CRM-03 — Contactar un lead por WhatsApp

**Como** Vendedor

**Quiero** generar un mensaje inicial para un lead

**Para** iniciar la conversación sin escribir los datos manualmente.

**Criterios de aceptación:**

- El botón **Contactar por WhatsApp** abre WhatsApp Web o la aplicación con el número del lead.
- El mensaje se genera con una plantilla prellenada y el nombre del contacto.
- El vendedor puede editar el mensaje antes de enviarlo.
- El sistema registra la fecha del último contacto.
- No se envían mensajes masivos ni correos automáticos.

**Trazabilidad:** RF-012, US-CRM-03.
