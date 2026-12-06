# Matriz de trazabilidad

La matriz relaciona los requisitos funcionales con las historias de usuario, los casos de uso y las pruebas previstas. Las especificaciones detalladas de cada caso de uso se encuentran en `docs/04-architecture/diagrams/04-use-case.md`.

## Requisitos funcionales

| Requisito | Módulo | Historia(s) | Caso(s) de uso | Verificación prevista |
|---|---|---|---|---|
| RF-001 | M1 Inventario | US-INV-01 | CU-INV-01 Registrar movimiento de inventario | Registrar entrada y salida con cantidad entera; comprobar actualización de stock y usuario responsable. |
| RF-002 | M1 Inventario | US-INV-01, US-INV-02 | CU-INV-01 Registrar movimiento de inventario; CU-INV-02 Consultar existencias y alertas | Consultar existencias antes y después de un movimiento; verificar búsqueda y filtros. |
| RF-003 | M1 Inventario | US-INV-03 | CU-INV-02 Consultar existencias y alertas | Configurar stock mínimo y comprobar resaltado y filtro de alertas. |
| RF-004 | M1 Inventario | US-INV-04 | CU-INV-03 Exportar reporte de inventario | Generar reporte por fecha y categoría; verificar totales y formato. |
| RF-005 | M2 Pedidos y Entregas | US-ENT-01, US-CAT-03 | CU-PED-01 Registrar pedido; CU-CAT-01 Realizar pedido por catálogo público | Registrar pedido con productos, cantidades y total; validar estado inicial y datos del cliente. |
| RF-006 | M2 Pedidos y Entregas | US-ENT-03 | CU-LOG-01 Coordinar entrega | Asignar una o varias órdenes a un repartidor; verificar estado y responsable. |
| RF-007 | M2 Pedidos y Entregas | US-ENT-04 | CU-LOG-01 Coordinar entrega | Crear ruta, ordenar paradas y consultar entregas asociadas. |
| RF-008 | M2 Pedidos y Entregas | US-ENT-05 | CU-REP-01 Entregar pedido asignado; CU-LOG-01 Coordinar entrega | Cambiar estados y comprobar fecha, hora, visibilidad y seguimiento por parte del coordinador. |
| RF-009 | M2 Pedidos y Entregas | US-ENT-06 | CU-REP-01 Entregar pedido asignado; CU-REP-02 Registrar novedad de entrega | Confirmar entrega o registrar novedad; validar persistencia del nombre, motivo o nota. |
| RF-010 | M3 CRM/Leads | US-CRM-01 | CU-CRM-01 Gestionar cliente potencial | Registrar lead y comprobar rechazo de teléfono duplicado. |
| RF-011 | M3 CRM/Leads | US-CRM-02 | CU-CRM-01 Gestionar cliente potencial | Cambiar zona y temperatura; comprobar filtros y registro de usuario. |
| RF-012 | M3 CRM/Leads | US-CRM-03 | CU-CRM-02 Contactar cliente potencial por WhatsApp | Generar enlace de WhatsApp con mensaje prellenado y registrar último contacto. |
| RF-013 | Transversal Catálogo | US-CAT-01 | CU-CAT-01 Realizar pedido por catálogo público | Consultar catálogo público sin autenticación; probar búsqueda, filtros y disponibilidad. |
| RF-014 | Transversal Catálogo | US-CAT-02 | CU-CAT-01 Realizar pedido por catálogo público | Agregar, modificar y eliminar productos; validar cantidades enteras y total. |
| RF-015 | Transversal Catálogo | US-CAT-03 | CU-CAT-01 Realizar pedido por catálogo público; CU-CAT-02 Enviar pedido por WhatsApp | Validar formulario y generar pre-orden y enlace de WhatsApp con el resumen del pedido. |
| RF-016 | M2 Pedidos y Entregas | US-ENT-02 | CU-PED-02 Validar comprobante de pago | Aprobar y rechazar pagos; comprobar descuento de stock, estados y motivo de cancelación. |
| RF-017 | Transversal Dashboard | US-DASH-01 | CU-DASH-01 Consultar dashboard | Consultar indicadores por rango de fechas y verificar permisos. |
| RF-018 | M1 Inventario | US-INV-04 | CU-INV-03 Exportar reporte de inventario | Exportar PDF con fecha, hora y datos del inventario; verificar que conserve la consulta. |
| RF-019 | Transversal Usuarios/Roles | US-USR-01, US-USR-02 | CU-USR-01 Iniciar sesión; CU-USR-02 Administrar usuarios y roles | Iniciar sesión con cada rol y comprobar accesos permitidos y denegados. |

## Relaciones entre casos de uso

| Relación | Casos de uso | Propósito |
|---|---|---|
| `<<include>>` | CU-CAT-01 Realizar pedido por catálogo público → CU-CAT-02 Enviar pedido por WhatsApp | El checkout siempre genera el mensaje y el enlace de WhatsApp. |
| `<<extend>>` | CU-INV-03 Exportar reporte de inventario → CU-INV-02 Consultar existencias y alertas | La exportación se ofrece desde una consulta filtrada. |
| `<<extend>>` | CU-CRM-02 Contactar cliente potencial por WhatsApp → CU-CRM-01 Gestionar cliente potencial | El contacto inicial se ejecuta sobre un lead existente. |
| `<<extend>>` | CU-REP-02 Registrar novedad de entrega → CU-REP-01 Entregar pedido asignado | Se registra una novedad cuando la entrega no se completa. |

Los casos de uso internos requieren una sesión válida creada por `CU-USR-01 Iniciar sesión` y respetan la matriz de acceso por rol documentada en `docs/03-processes/04-auth-flow.md`.

## Requisitos no funcionales

| Requisito | Criterio de verificación |
|---|---|
| RNF-001 | Revisión de usabilidad y consistencia visual en las pantallas principales. |
| RNF-002 | Prueba en resolución de escritorio y en vista móvil. |
| RNF-003 | Medición de tiempo de respuesta en operaciones de consulta y registro. |
| RNF-004 | Pruebas de autenticación, autorización y manejo de sesión. |
| RNF-005 | Revisión de disponibilidad y plan de recuperación. |
| RNF-006 | Prueba de crecimiento con datos de productos, clientes y pedidos. |
| RNF-007 | Prueba en Chrome, Edge y Firefox. |
| RNF-008 | Verificación del procedimiento de copia de seguridad. |
| RNF-009 | Revisión de tratamiento y protección de datos personales. |
| RNF-010 | Exportación de reportes en PDF y Excel. |
| RNF-011 | Revisión de estructura, documentación y convenciones de código. |
| RNF-012 | Prueba con varios usuarios y operaciones simultáneas. |

## Cobertura de historias

| Historias | Requisitos | Estado de documentación |
|---|---|---|
| US-INV-01 a US-INV-04 | RF-001 a RF-004, RF-018 | Documentada |
| US-ENT-01 a US-ENT-06 | RF-005 a RF-009, RF-016 | Documentada |
| US-CRM-01 a US-CRM-03 | RF-010 a RF-012 | Documentada |
| US-CAT-01 a US-CAT-03 | RF-013 a RF-015 | Documentada |
| US-USR-01 a US-USR-03 | RF-019, RNF-004, RNF-009, RNF-012 | Documentada |
| US-DASH-01 | RF-017 | Documentada |
