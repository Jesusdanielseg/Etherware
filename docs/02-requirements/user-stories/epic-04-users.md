# Épica 04 — Usuarios, roles y seguridad

## Descripción

Autenticar al personal interno de Fresitas, administrar usuarios y controlar el acceso a las funciones según el rol. El Cliente del portal público no requiere autenticación.

**Módulo:** Transversal Usuarios/Roles

**Requisitos:** RF-019, RNF-004, RNF-009, RNF-012

---

## US-USR-01 — Iniciar sesión

**Como** empleado de Fresitas

**Quiero** iniciar sesión con mi correo y contraseña

**Para** acceder al portal privado según mi rol.

**Criterios de aceptación:**

- El formulario solicita correo y contraseña.
- Las credenciales se validan contra la base de datos.
- La contraseña se almacena con un hash seguro y sal.
- Si las credenciales son incorrectas, se muestra un mensaje genérico.
- La sesión se cierra por inactividad.
- Un usuario inactivo no puede iniciar sesión.

**Trazabilidad:** RNF-004, RNF-009, US-USR-01.

---

## US-USR-02 — Administrar usuarios y roles

**Como** Administrador General

**Quiero** crear y editar usuarios y asignarles un rol

**Para** controlar qué funciones puede usar cada persona.

**Criterios de aceptación:**

- Solo el Administrador General puede crear, editar o desactivar usuarios.
- Los roles disponibles son Administrador General, Encargado de Bodega, Coordinador Logístico, Vendedor y Repartidor.
- Cada usuario tiene un correo único.
- El menú y las acciones visibles se ajustan al rol.
- El servidor valida los permisos en cada operación, no solo la interfaz.
- Un usuario desactivado no puede iniciar sesión.

**Trazabilidad:** RF-019, RNF-004, RNF-012, US-USR-02.

---

## US-USR-03 — Consultar auditoría de cambios

**Como** Administrador General

**Quiero** conocer quién registró o modificó la información crítica

**Para** mantener la trazabilidad de la operación.

**Criterios de aceptación:**

- Los movimientos de inventario, pedidos y leads guardan el usuario que los creó o modificó.
- La fecha y la hora del cambio se registran automáticamente.
- La interfaz muestra “Registrado por” y “Modificado por” cuando corresponde.
- La información de auditoría no se puede editar desde el portal.
- El Administrador General puede consultar el historial básico.

**Trazabilidad:** RNF-004, US-USR-03.
