# Matriz de trazabilidad

La matriz relaciona los requisitos funcionales con las historias de usuario, los casos de uso y las pruebas previstas. Los nombres de los casos de uso se desarrollan en `docs/04-architecture/diagrams/04-use-case.md`.

## Requisitos funcionales

| Requisito | Módulo | Historia(s) | Caso(s) de uso | Verificación prevista |
|---|---|---|---|---|
| RF-001 | M1 Inventario | US-INV-01 | CU-INV-01 Registrar movimiento | Registrar entrada y salida con cantidad entera; comprobar actualización de stock. |
| RF-002 | M1 Inventario | US-INV-02 | CU-INV-02 Consultar stock | Consultar existencias después de un movimiento; verificar búsqueda y filtros. |
| RF-003 | M1 Inventario | US-INV-03 | CU-INV-03 Revisar alertas | Configurar stock mínimo y comprobar resaltado y filtro de alertas. |
| RF-004 | M1 Inventario | US-INV-04 | CU-INV-04 Generar reporte | Generar reporte por fecha y categoría; verificar totales y formato. |
| RF-005 | M2 Pedidos y Entregas | US-ENT-01, US-CAT-03 | CU-ENT-01 Registrar pedido | Registrar pedido con productos, cantidades y total; validar estado inicial. |
| RF-006 | M2 Pedidos y Entregas | US-ENT-03 | CU-ENT-03 Asignar repartidor | Asignar una o varias órdenes a un repartidor; verificar estado. |
| RF-007 | M2 Pedidos y Entregas | US-ENT-04 | CU-ENT-04 Planificar ruta | Crear ruta, ordenar paradas y consultar entregas asociadas. |
| RF-008 | M2 Pedidos y Entregas | US-ENT-05 | CU-ENT-05 Actualizar entrega | Cambiar estados y comprobar fecha, hora y visibilidad. |
| RF-009 | M2 Pedidos y Entregas | US-ENT-06 | CU-ENT-06 Confirmar entrega | Confirmar entrega o registrar novedad; validar persistencia. |
| RF-010 | M3 CRM/Leads | US-CRM-01 | CU-CRM-01 Registrar lead | Registrar lead y comprobar rechazo de teléfono duplicado. |
| RF-011 | M3 CRM/Leads | US-CRM-02 | CU-CRM-02 Segmentar lead | Cambiar zona y temperatura; comprobar filtros. |
| RF-012 | M3 CRM/Leads | US-CRM-03 | CU-CRM-03 Contactar lead | Generar enlace de WhatsApp con mensaje prellenado. |
| RF-013 | Transversal Catálogo | US-CAT-01 | CU-CAT-01 Consultar catálogo | Consultar catálogo público sin autenticación; probar búsqueda y filtros. |
| RF-014 | Transversal Catálogo | US-CAT-02 | CU-CAT-02 Gestionar carrito | Agregar, modificar y eliminar productos; validar cantidades y total. |
| RF-015 | Transversal Catálogo | US-CAT-03 | CU-CAT-03 Checkout WhatsApp | Validar formulario y generar pre-orden y enlace de WhatsApp. |
| RF-016 | M2 Pedidos y Entregas | US-ENT-02 | CU-ENT-02 Validar pago | Aprobar y rechazar pagos; comprobar descuento de stock y estados. |
| RF-017 | Transversal Dashboard | US-DASH-01 | CU-DASH-01 Consultar dashboard | Consultar indicadores por rango de fechas y verificar permisos. |
| RF-018 | M1 Inventario | US-INV-04 | CU-INV-04 Generar reporte | Exportar PDF con fecha, hora y datos del inventario. |
| RF-019 | Transversal Usuarios/Roles | US-USR-01, US-USR-02 | CU-USR-01 Iniciar sesión; CU-USR-02 Administrar usuarios | Iniciar sesión con cada rol y comprobar accesos permitidos y denegados. |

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

| Historia | Requisito | Estado de documentación |
|---|---|---|
| US-INV-01 a US-INV-04 | RF-001 a RF-004, RF-018 | Documentada |
| US-ENT-01 a US-ENT-06 | RF-005 a RF-009, RF-016 | Documentada |
| US-CRM-01 a US-CRM-03 | RF-010 a RF-012 | Documentada |
| US-CAT-01 a US-CAT-03 | RF-013 a RF-015 | Documentada |
| US-USR-01 a US-USR-03 | RF-019, RNF-004, RNF-009, RNF-012 | Documentada |
| US-DASH-01 | RF-017 | Documentada |
