# Épica 05 — Catálogo público

## Descripción

Ofrecer un catálogo web para que el Cliente consulte los productos de Fresitas, arme un carrito y envíe su pedido por WhatsApp sin necesidad de registrarse.

**Módulo:** Transversal Catálogo

**Requisitos:** RF-013, RF-014, RF-015

---

## US-CAT-01 — Consultar el catálogo

**Como** Cliente

**Quiero** ver los productos disponibles con su precio e imagen

**Para** elegir qué deseo comprar.

**Criterios de aceptación:**

- El catálogo es público y no exige inicio de sesión.
- Muestra nombre, imagen, precio y disponibilidad.
- Permite filtrar por categoría y buscar por nombre.
- Los productos sin stock se muestran como no disponibles.
- La página es responsive y funciona en móvil y escritorio.

**Trazabilidad:** RF-013, US-CAT-01.

---

## US-CAT-02 — Gestionar el carrito

**Como** Cliente

**Quiero** agregar, modificar y eliminar productos del carrito

**Para** ajustar mi pedido antes de enviarlo.

**Criterios de aceptación:**

- Se puede agregar un producto disponible al carrito.
- La cantidad se expresa en números enteros y no supera el stock disponible.
- El carrito muestra subtotal y total.
- Se puede eliminar un producto o cambiar su cantidad.
- El carrito se conserva durante la sesión de navegación.

**Trazabilidad:** RF-014, US-CAT-02.

---

## US-CAT-03 — Realizar checkout por WhatsApp

**Como** Cliente

**Quiero** enviar mi pedido por WhatsApp con mis datos y el resumen del carrito

**Para** confirmar la compra sin crear una cuenta.

**Criterios de aceptación:**

- El formulario solicita nombre, teléfono, dirección y una nota opcional.
- El sistema valida los campos obligatorios y el formato del teléfono.
- Se genera una pre-orden en estado **Pendiente de pago**.
- Se abre WhatsApp con un mensaje que incluye los productos, cantidades y total.
- El pago no se procesa dentro de la aplicación; el vendedor lo valida manualmente.

**Trazabilidad:** RF-015, RF-005, RF-016, US-CAT-03.
