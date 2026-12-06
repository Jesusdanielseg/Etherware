# Casos de uso de Etherware

## 1. Propósito y enfoque

Este documento especifica los casos de uso del sistema por **objetivos de negocio** y no por pantallas o por cada requisito. Cada caso incluye actores, precondiciones, flujo principal, flujos alternativos, reglas de negocio, postcondiciones y trazabilidad.

La versión ampliada conserva los casos de uso originales del proyecto y los relaciona con los módulos M1 Inventario, M2 Pedidos y Entregas, M3 CRM/Leads y los componentes transversales de catálogo, usuarios/roles y dashboard.

## 2. Actores

| Actor | Tipo | Responsabilidad principal |
|---|---|---|
| Cliente | Externo | Consulta el catálogo, arma un carrito, envía un pedido por WhatsApp y consulta el estado de su pedido. No se autentica. |
| Usuario interno | Actor general | Representa a los empleados internos que inician sesión en el portal privado. |
| Vendedor | Interno | Registra pedidos, valida pagos y gestiona clientes potenciales. |
| Encargado de Bodega | Interno | Registra movimientos de inventario, consulta existencias y revisa alertas. |
| Coordinador Logístico | Interno | Asigna repartidores, planifica rutas y supervisa entregas. |
| Repartidor | Interno | Actualiza el estado de sus entregas, confirma entregas y registra novedades. |
| Administrador General | Interno | Administra usuarios, consulta el dashboard y supervisa la operación. |
| WhatsApp | Secundario externo | Canal de mensajería utilizado para enviar el pedido o iniciar el contacto con un lead. No ejecuta reglas del sistema. |

Los cinco roles internos heredan del actor **Usuario interno**; por ello todos requieren sesión para ejecutar los casos de uso privados. El Cliente no hereda de Usuario interno.

## 3. Diagrama de casos de uso

![Diagrama de casos de uso](./04-use-case.png)

- Imagen vectorial: [`04-use-case.svg`](./04-use-case.svg).
- Fuente editable Mermaid: [`04-use-case.mmd`](./04-use-case.mmd).
- Fuente Graphviz alternativa: [`04-use-case.dot`](./04-use-case.dot).
- Archivos originales preservados: [`use-cases/casos-uso-etherware-original.yaml`](./use-cases/casos-uso-etherware-original.yaml), `.dot`, `.png` y `.svg`.

## 4. Catálogo de casos de uso

| ID | Módulo | Caso de uso | Actor principal | Requisitos | Historias |
|---|---|---|---|---|---|
| CU-CAT-01 | Transversal Catálogo | Realizar pedido por catálogo público | Cliente | RF-013, RF-014, RF-015 | US-CAT-01, US-CAT-02, US-CAT-03 |
| CU-CAT-02 | Transversal Catálogo | Enviar pedido por WhatsApp | Cliente | RF-015 | US-CAT-03 |
| CU-CAT-03 | Transversal Catálogo | Consultar estado del pedido | Cliente | Caso original; apoya RF-005 | US-CAT-03 |
| CU-INV-01 | M1 Inventario | Registrar movimiento de inventario | Encargado de Bodega | RF-001, RF-002 | US-INV-01 |
| CU-INV-02 | M1 Inventario | Consultar existencias y alertas | Encargado de Bodega / Administrador General | RF-002, RF-003 | US-INV-02, US-INV-03 |
| CU-INV-03 | M1 Inventario | Exportar reporte de inventario | Administrador General | RF-004, RF-018 | US-INV-04 |
| CU-PED-01 | M2 Pedidos y Entregas | Registrar pedido | Vendedor / Coordinador Logístico | RF-005 | US-ENT-01 |
| CU-PED-02 | M2 Pedidos y Entregas | Validar comprobante de pago | Vendedor | RF-016 | US-ENT-02 |
| CU-LOG-01 | M2 Pedidos y Entregas | Coordinar entrega | Coordinador Logístico | RF-006, RF-007, RF-008 | US-ENT-03, US-ENT-04 |
| CU-REP-01 | M2 Pedidos y Entregas | Entregar pedido asignado | Repartidor | RF-008, RF-009 | US-ENT-05, US-ENT-06 |
| CU-REP-02 | M2 Pedidos y Entregas | Registrar novedad de entrega | Repartidor | RF-009 | US-ENT-06 |
| CU-CRM-01 | M3 CRM/Leads | Gestionar cliente potencial | Vendedor / Administrador General | RF-010, RF-011 | US-CRM-01, US-CRM-02 |
| CU-CRM-02 | M3 CRM/Leads | Contactar cliente potencial por WhatsApp | Vendedor | RF-012 | US-CRM-03 |
| CU-USR-01 | Transversal Usuarios/Roles | Iniciar sesión | Usuario interno | RF-019, RNF-004 | US-USR-01 |
| CU-USR-02 | Transversal Usuarios/Roles | Administrar usuarios y roles | Administrador General | RF-019 | US-USR-02 |
| CU-DASH-01 | Transversal Dashboard | Consultar dashboard | Administrador General | RF-017 | US-DASH-01 |

## 5. Relaciones entre casos de uso

| Caso base | Relación | Caso relacionado | Punto de extensión o justificación |
|---|---|---|---|
| CU-CAT-01 Realizar pedido por catálogo público | `<<include>>` | CU-CAT-02 Enviar pedido por WhatsApp | Todo checkout confirmado genera el mensaje y el enlace de WhatsApp. |
| CU-INV-02 Consultar existencias y alertas | `<<extend>>` | CU-INV-03 Exportar reporte de inventario | Extensión “Exportar reporte” disponible desde la consulta filtrada. |
| CU-CRM-01 Gestionar cliente potencial | `<<extend>>` | CU-CRM-02 Contactar cliente potencial por WhatsApp | Extensión “Contacto inicial” disponible sobre un lead existente. |
| CU-REP-01 Entregar pedido asignado | `<<extend>>` | CU-REP-02 Registrar novedad de entrega | Extensión “Entrega no completada” cuando el pedido no puede entregarse. |

`CU-USR-01 Iniciar sesión` es precondición de todos los casos de uso internos; no se repite como inclusión en cada uno para no sobrecargar el diagrama.

## 6. Especificaciones detalladas

### CU-CAT-01 — Realizar pedido por catálogo público

- **Módulo:** Transversal Catálogo.
- **Actor principal:** Cliente.
- **Actores secundarios:** WhatsApp (servicio externo).
- **Relación:** Incluye `CU-CAT-02 Enviar pedido por WhatsApp`.
- **Requisitos:** RF-013, RF-014, RF-015.
- **Historias:** US-CAT-01, US-CAT-02, US-CAT-03.

**Objetivo:** permitir que el Cliente arme un pedido con productos disponibles y lo envíe a Fresitas por WhatsApp sin crear una cuenta.

**Precondiciones:** el catálogo tiene productos activos con stock y precio configurados; existe un número de WhatsApp de atención configurado para la empresa.

**Disparador:** el Cliente ingresa al portal público y consulta el catálogo.

**Postcondición de éxito:** existe una pre-orden en estado **Pendiente de pago** asociada a los datos de contacto y al detalle de productos; el Cliente recibe un enlace de WhatsApp con el resumen.

**Reglas de negocio:**

- El catálogo es público y no exige autenticación.
- Las cantidades son enteras y no superan el stock disponible en el momento de agregar al carrito.
- Los precios y el total se calculan en el servidor; no se confía en valores enviados por el navegador.
- La pre-orden no descuenta stock ni confirma un pago; el pago se valida manualmente en `CU-PED-02`.
- El pedido se identifica con un código legible para el Cliente y para el personal interno.

**Flujo principal:**

1. El Cliente abre el catálogo y el sistema muestra los productos activos con imagen, nombre, precio y disponibilidad.
2. El Cliente busca o filtra por categoría y selecciona un producto.
3. El sistema muestra el detalle y permite agregar una cantidad entera al carrito.
4. El Cliente ajusta cantidades o elimina productos hasta completar su compra.
5. El Cliente abre el checkout e ingresa nombre, teléfono, dirección y una nota opcional.
6. El sistema valida los campos obligatorios, el formato del teléfono y que el carrito no esté vacío.
7. El sistema calcula el total y crea la pre-orden en estado **Pendiente de pago**.
8. El sistema ejecuta `CU-CAT-02` para generar el mensaje y el enlace de WhatsApp.
9. El sistema muestra el código del pedido y una confirmación con el enlace; el Cliente puede abrir WhatsApp para enviar el mensaje.

**Flujos alternativos y excepciones:**

- **A1. Carrito vacío:** el checkout se bloquea y se muestra un mensaje para agregar al menos un producto.
- **A2. Stock insuficiente:** si la cantidad supera el stock actual, el sistema informa la cantidad disponible y no modifica el carrito.
- **A3. Producto inactivo o agotado durante la compra:** al consultar o confirmar, el sistema informa la novedad y solicita retirar el producto o ajustar la cantidad.
- **A4. Datos de contacto inválidos:** no se crea la pre-orden; se resaltan los campos con errores.
- **E1. Error al guardar la pre-orden:** no se genera enlace de WhatsApp y la operación se revierte; se informa al Cliente para intentar nuevamente.

### CU-CAT-02 — Enviar pedido por WhatsApp

- **Módulo:** Transversal Catálogo.
- **Actor principal:** Cliente.
- **Actores secundarios:** WhatsApp.
- **Relación:** Es incluido por `CU-CAT-01`.
- **Requisitos:** RF-015.
- **Historias:** US-CAT-03.

**Objetivo:** generar un mensaje prellenado con el pedido y abrir WhatsApp para que el Cliente lo envíe a Fresitas.

**Precondiciones:** existe una pre-orden creada con detalle de productos, total y datos de contacto; el número de atención de Fresitas está configurado.

**Disparador:** confirmación del checkout en `CU-CAT-01`.

**Postcondición de éxito:** la pre-orden conserva el enlace o mensaje generado y el Cliente puede continuar la conversación en WhatsApp.

**Reglas de negocio:**

- El sistema no envía mensajes automáticamente: genera el texto y abre o muestra el enlace para que el Cliente lo envíe.
- El mensaje incluye código de pedido, nombre, teléfono, dirección, productos, cantidades, total y nota.
- El enlace usa el formato `https://wa.me/<numero>?text=<mensaje-codificado>`.
- Los caracteres especiales del mensaje se codifican para no romper el enlace.

**Flujo principal:**

1. El sistema recupera la pre-orden recién creada.
2. El sistema arma el texto con los datos del Cliente y el detalle del carrito.
3. El sistema construye el enlace de WhatsApp con el número configurado.
4. El sistema registra el enlace generado en la pre-orden.
5. El sistema muestra el enlace y ofrece abrir WhatsApp.
6. El Cliente envía el mensaje desde su cuenta de WhatsApp.

**Flujos alternativos y excepciones:**

- **A1. El Cliente no tiene WhatsApp disponible:** el sistema mantiene visible el mensaje y el enlace para copiarlo y enviarlo posteriormente.
- **E1. Número de atención no configurado:** no se puede generar el enlace; se informa al Cliente y se registra el error para el administrador.
- **E2. Error al guardar el enlace:** la pre-orden permanece creada y el sistema muestra el enlace generado igualmente, registrando la incidencia.

### CU-CAT-03 — Consultar estado del pedido

- **Módulo:** Transversal Catálogo.
- **Actor principal:** Cliente.
- **Requisitos:** caso original conservado; apoya RF-005.
- **Historias:** US-CAT-03.

**Objetivo:** permitir que el Cliente consulte el estado de un pedido sin iniciar sesión.

**Precondiciones:** existe un pedido registrado con código y teléfono de contacto.

**Disparador:** el Cliente ingresa el código del pedido y su teléfono en la consulta pública.

**Postcondición de éxito:** el sistema muestra el estado actual y las fechas relevantes del pedido, sin exponer información interna.

**Reglas de negocio:**

- Solo se muestra información del pedido si coinciden el código y el teléfono de contacto.
- No se muestran datos de usuarios internos, direcciones de otras personas ni información del inventario.
- Los mensajes de error no revelan si un código existe cuando el teléfono no coincide.

**Flujo principal:**

1. El Cliente ingresa código de pedido y teléfono.
2. El sistema valida los campos y busca la coincidencia.
3. El sistema muestra estado del pago, estado de la entrega, fecha de creación y productos solicitados.
4. El sistema no permite modificar el pedido ni el estado.

**Flujos alternativos y excepciones:**

- **A1. Código o teléfono incorrectos:** se muestra un mensaje genérico de consulta sin resultados.
- **A2. Pedido cancelado:** se muestra el estado y el motivo general de cancelación, sin datos internos.

### CU-INV-01 — Registrar movimiento de inventario

- **Módulo:** M1 Inventario.
- **Actor principal:** Encargado de Bodega.
- **Requisitos:** RF-001, RF-002.
- **Historias:** US-INV-01.

**Objetivo:** registrar una entrada, salida o devolución de un producto o insumo y mantener actualizado su stock.

**Precondiciones:** el usuario tiene sesión activa con rol Encargado de Bodega; el producto o insumo existe y está activo.

**Disparador:** el Encargado de Bodega selecciona la opción de registrar movimiento en el panel de inventario.

**Postcondición de éxito:** el movimiento queda guardado con usuario, fecha y hora; el stock se actualiza en la misma transacción; si corresponde, se genera una alerta de stock bajo.

**Reglas de negocio:**

- Producto e insumo son entidades distintas y no se mezclan en un mismo registro.
- La cantidad debe ser un número entero mayor que cero.
- Los tipos permitidos son **Entrada**, **Salida** y **Devolución**.
- Una salida no puede dejar el stock en un valor negativo.
- El stock se actualiza inmediatamente; no se permite editar el movimiento para alterar el stock retrospectivamente.
- Las alertas son visuales y no generan correos automáticos.

**Flujo principal:**

1. El usuario abre el formulario de movimiento.
2. Selecciona el tipo de movimiento y un producto o insumo activo.
3. Ingresa una cantidad entera y una nota opcional.
4. El sistema valida los datos y, si es una salida, comprueba que exista stock suficiente.
5. El sistema registra el movimiento con el usuario de la sesión y la marca de tiempo.
6. El sistema actualiza el stock dentro de la misma transacción.
7. El sistema compara el nuevo stock con el mínimo configurado y genera o actualiza la alerta correspondiente.
8. El sistema muestra la confirmación y el stock resultante.

**Flujos alternativos y excepciones:**

- **A1. Cantidad inválida:** se rechazan valores vacíos, cero, negativos o decimales.
- **A2. Stock insuficiente para salida:** se informa la cantidad disponible y no se registra el movimiento.
- **A3. Producto o insumo inactivo:** no se permite seleccionarlo ni registrar movimientos.
- **E1. Error de base de datos:** se revierte la transacción completa y se muestra un mensaje general.

### CU-INV-02 — Consultar existencias y alertas

- **Módulo:** M1 Inventario.
- **Actor principal:** Encargado de Bodega o Administrador General.
- **Requisitos:** RF-002, RF-003.
- **Historias:** US-INV-02, US-INV-03.

**Objetivo:** consultar el stock actual de productos e insumos e identificar los que están en nivel crítico.

**Precondiciones:** el usuario tiene sesión activa y permisos de consulta de inventario.

**Disparador:** el usuario abre el panel de inventario.

**Postcondición de éxito:** el usuario visualiza existencias, stock mínimo y alertas sin modificar datos.

**Reglas de negocio:**

- El estado de alerta se calcula cuando el stock es menor o igual al stock mínimo.
- Los productos y los insumos se identifican con un tipo visible.
- La consulta admite búsqueda por nombre y filtros por categoría y tipo.
- La alerta debe ser visible también en el dashboard del Administrador.

**Flujo principal:**

1. El usuario abre el listado de inventario.
2. El sistema muestra nombre, tipo, categoría, unidad, stock actual, stock mínimo y estado.
3. El usuario aplica búsqueda o filtros.
4. El sistema resalta los registros con stock menor o igual al mínimo.
5. El usuario puede activar el filtro “Solo alertas” para revisar los productos e insumos críticos.

**Flujos alternativos y excepciones:**

- **A1. Sin resultados:** se informa que no hay registros para los filtros seleccionados.
- **A2. Usuario sin permiso de inventario:** el servidor rechaza la solicitud aunque el usuario intente abrir la ruta directamente.
- **Punto de extensión:** desde la consulta filtrada se puede ejecutar `CU-INV-03 Exportar reporte de inventario`.

### CU-INV-03 — Exportar reporte de inventario

- **Módulo:** M1 Inventario.
- **Actor principal:** Administrador General.
- **Relación:** Extiende `CU-INV-02` en el punto de extensión “Exportar reporte”.
- **Requisitos:** RF-004, RF-018, RNF-010.
- **Historias:** US-INV-04.

**Objetivo:** generar un reporte de inventario y costos en PDF o Excel para revisión administrativa.

**Precondiciones:** existe una consulta de inventario y el usuario tiene rol Administrador General.

**Disparador:** el usuario selecciona la opción de exportar desde la consulta de existencias.

**Postcondición de éxito:** se descarga un archivo con los datos del momento de la consulta, la fecha y hora de generación y el usuario que lo generó.

**Reglas de negocio:**

- El reporte incluye producto o insumo, tipo, categoría, unidad, stock actual, stock mínimo y costo unitario.
- El rango de fechas y la categoría son opcionales; si no se seleccionan, se usa la consulta visible.
- La generación del PDF no modifica datos del inventario.
- El formato PDF conserva los datos del momento de la consulta; no se recalcula al abrirlo.

**Flujo principal:**

1. El usuario activa la exportación desde el listado filtrado.
2. Selecciona el formato PDF o Excel y confirma el rango de fechas o categoría.
3. El sistema valida el rango y consulta los datos correspondientes.
4. El sistema genera el archivo con la fecha y hora de generación.
5. El sistema descarga el archivo y registra la solicitud en el historial.

**Flujos alternativos y excepciones:**

- **A1. Rango de fechas inválido:** se informa el error y no se genera el archivo.
- **A2. Sin resultados:** se permite descargar un reporte vacío con la leyenda de que no hay datos o se solicita ajustar el filtro.
- **E1. Error de generación:** se informa el fallo sin descargar un archivo incompleto.

### CU-PED-01 — Registrar pedido

- **Módulo:** M2 Pedidos y Entregas.
- **Actor principal:** Vendedor o Coordinador Logístico.
- **Requisitos:** RF-005.
- **Historias:** US-ENT-01.

**Objetivo:** registrar un pedido con cliente, productos y cantidades para iniciar su proceso de pago y entrega.

**Precondiciones:** el usuario tiene sesión activa; el cliente puede existir como lead o registrarse con nombre, teléfono y dirección.

**Disparador:** el usuario registra un pedido recibido por WhatsApp o por atención directa.

**Postcondición de éxito:** existe un pedido en estado **Pendiente de pago** con detalle de productos y total calculado; el stock no se ha descontado.

**Reglas de negocio:**

- El pedido puede asociarse a un lead existente o crear un cliente nuevo.
- No se permiten productos inactivos ni cantidades enteras menores o iguales a cero.
- El total se calcula en el servidor con los precios vigentes.
- Si no hay stock suficiente, el sistema advierte antes de guardar, pero no descuenta existencias.
- El pedido no se considera pagado hasta ejecutar `CU-PED-02`.

**Flujo principal:**

1. El usuario selecciona “Nuevo pedido”.
2. Asocia un lead existente o registra nombre, teléfono y dirección del cliente.
3. Agrega productos y cantidades enteras.
4. El sistema valida disponibilidad y calcula subtotales y total.
5. El usuario confirma los datos del pedido.
6. El sistema guarda el pedido en estado **Pendiente de pago** y registra el usuario creador.
7. El sistema muestra el código del pedido y su estado inicial.

**Flujos alternativos y excepciones:**

- **A1. Teléfono de cliente ya existente:** se ofrece asociar el pedido al registro existente en lugar de duplicar el cliente.
- **A2. Producto agotado:** el sistema advierte y permite retirarlo o reducir la cantidad antes de guardar.
- **A3. Pedido sin productos:** se bloquea el guardado y se solicita agregar al menos uno.
- **E1. Error de persistencia:** no se crea el pedido y se muestra un mensaje general.

### CU-PED-02 — Validar comprobante de pago

- **Módulo:** M2 Pedidos y Entregas.
- **Actor principal:** Vendedor.
- **Actor secundario:** Administrador General (supervisión).
- **Requisitos:** RF-016.
- **Historias:** US-ENT-02.

**Objetivo:** revisar el comprobante recibido por WhatsApp y decidir si el pedido queda pagado y pasa a preparación.

**Precondiciones:** existe un pedido en estado **Pendiente de pago**; el Cliente envió el comprobante por WhatsApp; el usuario tiene sesión y rol autorizado.

**Disparador:** el Vendedor abre el pedido pendiente y selecciona “Validar pago”.

**Postcondición de éxito:** si se aprueba, el pedido pasa a **Pago validado** y luego a **En preparación**, se registra la validación y se descuenta el stock de los productos vendidos una sola vez. Si se rechaza, el pedido queda **Cancelado** con el motivo registrado.

**Reglas de negocio:**

- La validación es manual; el sistema no consulta pasarelas de pago.
- Solo el Vendedor o el Administrador General autorizado pueden validar o rechazar.
- La aprobación exige stock suficiente y se ejecuta en una transacción.
- El descuento de stock se realiza únicamente al aprobar el pago.
- Un pedido ya validado o cancelado no puede validarse nuevamente.

**Flujo principal:**

1. El Vendedor abre la lista de pedidos pendientes.
2. Selecciona un pedido y revisa cliente, productos, total y enlace de WhatsApp.
3. El Vendedor verifica el comprobante recibido en la conversación de WhatsApp.
4. Si el pago es válido, selecciona “Aprobar pago”.
5. El sistema vuelve a verificar la disponibilidad de stock.
6. El sistema descuenta las cantidades vendidas, registra el movimiento de salida, guarda el usuario y la fecha de validación.
7. El sistema cambia el estado a **Pago validado** y luego a **En preparación**.
8. El sistema muestra la confirmación de la validación.

**Flujos alternativos y excepciones:**

- **A1. Pago rechazado:** el usuario registra el motivo; el pedido pasa a **Cancelado** sin descontar stock.
- **A2. Comprobante ilegible o incompleto:** se registra la observación y el pedido permanece **Pendiente de pago** hasta recibir uno válido.
- **A3. Stock insuficiente al validar:** no se aprueba el pago; se informa la existencia actual y se permite rechazar o ajustar el pedido.
- **A4. Doble validación concurrente:** el sistema bloquea o rechaza la segunda operación porque el estado ya cambió.

### CU-LOG-01 — Coordinar entrega

- **Módulo:** M2 Pedidos y Entregas.
- **Actor principal:** Coordinador Logístico.
- **Requisitos:** RF-006, RF-007, RF-008.
- **Historias:** US-ENT-03, US-ENT-04.

**Objetivo:** organizar el despacho de los pedidos pagados asignando repartidores y definiendo una ruta básica.

**Precondiciones:** el usuario tiene sesión con rol Coordinador Logístico; existen pedidos en estado **En preparación** o **Pago validado**; hay usuarios activos con rol Repartidor.

**Disparador:** el Coordinador Logístico abre la bandeja de pedidos listos para despacho.

**Postcondición de éxito:** los pedidos seleccionados quedan en estado **Asignada** con repartidor responsable y, si se creó una ruta, esta contiene las paradas ordenadas.

**Reglas de negocio:**

- Solo el Coordinador Logístico o el Administrador General pueden asignar pedidos.
- Solo se asignan usuarios activos con rol Repartidor.
- Una orden no puede estar asignada a dos repartidores activos al mismo tiempo.
- La ruta es una planificación básica: nombre, fecha, repartidor y orden de paradas; no calcula tiempos de tráfico.
- La asignación registra fecha, hora y usuario responsable.

**Flujo principal:**

1. El Coordinador consulta los pedidos listos para despacho.
2. Selecciona una o varias órdenes compatibles.
3. Elige un Repartidor activo de la lista.
4. El sistema valida que las órdenes sigan disponibles y que el repartidor esté activo.
5. El sistema cambia las órdenes a **Asignada** y registra la asignación.
6. El Coordinador crea una ruta con nombre, fecha y repartidor.
7. El Coordinador ordena las paradas y guarda la ruta.
8. El sistema muestra el resumen de pedidos, repartidor y ruta.

**Flujos alternativos y excepciones:**

- **A1. No hay repartidores activos:** se informa la situación y no se permite asignar.
- **A2. Pedido no disponible:** si otra persona ya lo asignó o cambió de estado, se actualiza la lista y se rechaza la asignación.
- **A3. Repartidor desactivado durante la asignación:** se cancela la operación y se solicita elegir otro.
- **A4. Ruta sin paradas:** se guarda únicamente si se confirma una ruta vacía; el sistema advierte antes de hacerlo.
- **E1. Error al guardar la asignación:** no se cambia el estado de ninguna orden.

### CU-REP-01 — Entregar pedido asignado

- **Módulo:** M2 Pedidos y Entregas.
- **Actor principal:** Repartidor.
- **Requisitos:** RF-008, RF-009.
- **Historias:** US-ENT-05, US-ENT-06.

**Objetivo:** permitir que el Repartidor actualice el avance de sus entregas y confirme la recepción del pedido.

**Precondiciones:** el Repartidor tiene sesión activa y al menos un pedido asignado; el pedido no ha sido confirmado ni cerrado.

**Disparador:** el Repartidor abre su lista de entregas desde un dispositivo móvil.

**Postcondición de éxito:** la entrega queda marcada como **Entregado**, con fecha, hora y nombre de quien recibe; si no se pudo entregar, se ejecuta `CU-REP-02`.

**Reglas de negocio:**

- El Repartidor solo puede actualizar las órdenes asignadas a su usuario.
- Los estados válidos son **En camino**, **Entregado** y **Fallido**.
- Cada cambio de estado registra fecha y hora.
- La entrega se confirma con el nombre de quien recibe y una nota opcional; no se exige firma electrónica.
- Si el Repartidor intenta confirmar una entrega ya cerrada, el sistema rechaza la operación.

**Flujo principal:**

1. El Repartidor consulta sus pedidos asignados y la ruta del día.
2. Selecciona un pedido y marca el estado **En camino**.
3. Al llegar al destino, solicita el nombre de quien recibe y una nota opcional.
4. El Repartidor confirma la entrega.
5. El sistema registra estado **Entregado**, fecha, hora y usuario.
6. El sistema muestra la confirmación y actualiza la lista de entregas.
7. El Coordinador Logístico puede ver el nuevo estado en su panel.

**Flujos alternativos y excepciones:**

- **A1. No se puede entregar:** el Repartidor activa la extensión `CU-REP-02 Registrar novedad de entrega`.
- **A2. Pedido no asignado al Repartidor:** el servidor deniega la actualización.
- **A3. Transición inválida:** si intenta pasar de **Entregado** a **En camino**, el sistema conserva el estado y muestra el error.
- **E1. Pérdida de conexión:** el sistema no muestra la operación como confirmada hasta recibir respuesta del servidor; el Repartidor puede reintentar.

### CU-REP-02 — Registrar novedad de entrega

- **Módulo:** M2 Pedidos y Entregas.
- **Actor principal:** Repartidor.
- **Relación:** Extiende `CU-REP-01` en el punto de extensión “Entrega no completada”.
- **Requisitos:** RF-009.
- **Historias:** US-ENT-06.

**Objetivo:** dejar constancia del motivo por el cual una entrega no pudo completarse para que Logística pueda reprogramarla.

**Precondiciones:** existe una entrega asignada al Repartidor que fue intentada o no pudo realizarse.

**Disparador:** el Repartidor no logra entregar el pedido y selecciona “Registrar novedad”.

**Postcondición de éxito:** la entrega queda en estado **Fallido** con motivo, detalle, fecha, hora y usuario; el Coordinador Logístico puede consultar la novedad y reprogramar la entrega.

**Reglas de negocio:**

- El motivo es obligatorio y se selecciona entre **Cliente ausente**, **Dirección incorrecta**, **Pedido rechazado** u **Otro**.
- Si el motivo es **Otro**, el detalle es obligatorio.
- La novedad no elimina el pedido; solo registra el resultado de la entrega.
- La reprogramación y reasignación las realiza el Coordinador Logístico mediante `CU-LOG-01`.

**Flujo principal:**

1. El Repartidor selecciona “Registrar novedad” sobre la entrega.
2. Elige el motivo de la novedad y agrega el detalle cuando corresponde.
3. Confirma el registro.
4. El sistema guarda la novedad con fecha, hora y usuario.
5. El sistema cambia la entrega a **Fallido** y la muestra al Coordinador Logístico.

**Flujos alternativos y excepciones:**

- **A1. Motivo vacío o detalle faltante para “Otro”:** se bloquea el registro y se señala el campo.
- **A2. Entrega ya entregada:** no se permite registrar una novedad sobre un pedido cerrado.

### CU-CRM-01 — Gestionar cliente potencial

- **Módulo:** M3 CRM/Leads.
- **Actor principal:** Vendedor o Administrador General.
- **Requisitos:** RF-010, RF-011.
- **Historias:** US-CRM-01, US-CRM-02.

**Objetivo:** registrar, consultar y clasificar clientes potenciales para darles seguimiento comercial.

**Precondiciones:** el usuario tiene sesión activa con permisos de CRM.

**Disparador:** el Vendedor recibe el contacto de una persona interesada o revisa la lista de leads.

**Postcondición de éxito:** el lead queda registrado en estado **Nuevo** con teléfono único; la segmentación por zona y temperatura queda disponible.

**Reglas de negocio:**

- Nombre completo, teléfono de WhatsApp y origen son datos mínimos.
- El teléfono de WhatsApp es el identificador lógico y no puede duplicarse.
- Los orígenes pueden ser Instagram, referido, local u otro origen informado.
- La zona puede ser Norte, Centro o Sur; la temperatura puede ser Frío, Tibio o Caliente.
- El estado inicial es **Nuevo**; la segmentación se puede actualizar con usuario y fecha.

**Flujo principal:**

1. El Vendedor abre la lista de leads o selecciona “Nuevo lead”.
2. Ingresa nombre completo, teléfono, origen y datos opcionales como zona y temperatura.
3. El sistema valida campos y comprueba que el teléfono no exista.
4. El sistema guarda el lead en estado **Nuevo**.
5. El Vendedor puede filtrar la lista por zona, temperatura o estado.
6. El Vendedor actualiza la segmentación cuando obtiene más información.

**Flujos alternativos y excepciones:**

- **A1. Teléfono duplicado:** el sistema muestra el lead existente y ofrece consultarlo o actualizarlo en lugar de crear otro.
- **A2. Datos obligatorios incompletos:** no se guarda el lead y se resaltan los campos.
- **A3. Teléfono con formato inválido:** se solicita corregir el número.
- **Punto de extensión:** sobre un lead existente se puede ejecutar `CU-CRM-02 Contactar cliente potencial por WhatsApp`.

### CU-CRM-02 — Contactar cliente potencial por WhatsApp

- **Módulo:** M3 CRM/Leads.
- **Actor principal:** Vendedor.
- **Relación:** Extiende `CU-CRM-01` en el punto de extensión “Contacto inicial”.
- **Requisitos:** RF-012.
- **Historias:** US-CRM-03.

**Objetivo:** iniciar la conversación con un lead mediante WhatsApp usando un mensaje prellenado.

**Precondiciones:** existe un lead con teléfono de WhatsApp válido; el Vendedor tiene sesión activa.

**Disparador:** el Vendedor selecciona “Contactar por WhatsApp” en un lead.

**Postcondición de éxito:** se abre WhatsApp con el número y mensaje prellenado; el lead registra la fecha de último contacto.

**Reglas de negocio:**

- El mensaje se genera con una plantilla editable que incluye el nombre del lead.
- El sistema no envía mensajes masivos ni correos automáticos.
- La fecha de último contacto se registra cuando el Vendedor confirma que inició el contacto.
- El enlace usa `wa.me` con el teléfono y el texto codificado.

**Flujo principal:**

1. El Vendedor abre un lead existente.
2. Selecciona “Contactar por WhatsApp”.
3. El sistema valida el teléfono y genera el mensaje con el nombre del lead.
4. El sistema muestra el mensaje editable y el enlace de WhatsApp.
5. El Vendedor abre WhatsApp y envía el mensaje.
6. El sistema actualiza la fecha de último contacto del lead.

**Flujos alternativos y excepciones:**

- **A1. Teléfono inválido o ausente:** se informa el error y se solicita actualizar el lead.
- **A2. El Vendedor cancela antes de enviar:** no se actualiza la fecha de último contacto.
- **E1. Error al generar el enlace:** se muestra el mensaje para copiar manualmente y se registra la incidencia.

### CU-USR-01 — Iniciar sesión

- **Módulo:** Transversal Usuarios/Roles.
- **Actor principal:** Usuario interno.
- **Requisitos:** RF-019, RNF-004.
- **Historias:** US-USR-01.

**Objetivo:** autenticar a un empleado y crear una sesión del servidor con su rol.

**Precondiciones:** existe un usuario activo con correo único y contraseña almacenada con hash y sal.

**Disparador:** el empleado ingresa al portal privado y abre el formulario de inicio de sesión.

**Postcondición de éxito:** existe una sesión activa asociada al usuario y su rol; el usuario es redirigido al dashboard.

**Reglas de negocio:**

- El correo electrónico es único por usuario.
- La contraseña nunca se guarda ni se muestra en texto plano.
- Un error de credenciales muestra un mensaje genérico.
- Un usuario inactivo no puede iniciar sesión.
- La sesión expira por inactividad y se invalida al cerrar sesión.

**Flujo principal:**

1. El empleado ingresa correo y contraseña.
2. El sistema valida que los campos estén completos.
3. El sistema busca al usuario activo y verifica la contraseña contra el hash.
4. Si es correcto, el sistema crea una sesión con identificador de usuario y rol.
5. El sistema redirige al dashboard y habilita las opciones del rol.

**Flujos alternativos y excepciones:**

- **A1. Credenciales incorrectas:** se muestra “Credenciales inválidas” sin indicar si falló el correo o la contraseña.
- **A2. Usuario inactivo:** se rechaza el acceso con mensaje genérico.
- **A3. Sesión expirada:** se invalida la sesión y se redirige al login sin ejecutar la operación solicitada.

### CU-USR-02 — Administrar usuarios y roles

- **Módulo:** Transversal Usuarios/Roles.
- **Actor principal:** Administrador General.
- **Requisitos:** RF-019.
- **Historias:** US-USR-02.

**Objetivo:** crear, editar, activar o desactivar usuarios internos y asignarles un rol.

**Precondiciones:** el actor tiene sesión activa con rol Administrador General.

**Disparador:** el Administrador abre la gestión de usuarios.

**Postcondición de éxito:** el usuario queda creado o actualizado con un rol válido y estado de acceso correcto.

**Reglas de negocio:**

- Solo el Administrador General puede administrar usuarios y roles.
- Los roles disponibles son Administrador General, Encargado de Bodega, Coordinador Logístico, Vendedor y Repartidor.
- El correo de cada usuario es único.
- La contraseña se asigna con hash y sal; nunca se muestra en pantalla después de guardarla.
- Un usuario desactivado no puede iniciar sesión ni mantener una sesión activa.
- El Administrador no puede eliminar su propio acceso activo por accidente.

**Flujo principal:**

1. El Administrador consulta el listado de usuarios y su estado.
2. Selecciona “Nuevo usuario” o edita uno existente.
3. Ingresa nombre, correo, rol y estado.
4. El sistema valida correo único, rol permitido y campos obligatorios.
5. El sistema guarda los cambios y registra la fecha y el usuario administrador.
6. El sistema muestra la confirmación y actualiza el listado.

**Flujos alternativos y excepciones:**

- **A1. Correo duplicado:** no se guarda el cambio y se informa el usuario existente.
- **A2. Rol no permitido:** el servidor rechaza la solicitud aunque se manipule el formulario.
- **A3. Intento de desactivar al último Administrador General activo:** se bloquea para no dejar el sistema sin administración.
- **E1. Usuario sin permiso:** se muestra acceso denegado y se registra el intento.

### CU-DASH-01 — Consultar dashboard

- **Módulo:** Transversal Dashboard.
- **Actor principal:** Administrador General.
- **Requisitos:** RF-017.
- **Historias:** US-DASH-01.

**Objetivo:** visualizar indicadores consolidados de ventas, inventario y entregas para apoyar la toma de decisiones.

**Precondiciones:** el usuario tiene sesión activa con rol Administrador General.

**Disparador:** el Administrador inicia sesión o abre el módulo Dashboard.

**Postcondición de éxito:** se muestran indicadores actualizados según el rango de fechas consultado, sin modificar datos.

**Reglas de negocio:**

- El dashboard es de solo lectura.
- Muestra ventas del periodo, pedidos registrados, productos más vendidos, alertas de stock y resumen de estados de entrega.
- Los indicadores se calculan con datos persistidos; no se ingresan valores manuales.
- El acceso está restringido al Administrador General.

**Flujo principal:**

1. El Administrador abre el dashboard.
2. El sistema muestra el resumen del periodo actual.
3. El Administrador selecciona un rango de fechas.
4. El sistema valida el rango y consulta ventas, productos, stock y entregas.
5. El sistema presenta tarjetas, tablas y gráficos actualizados.

**Flujos alternativos y excepciones:**

- **A1. Rango de fechas inválido:** se conserva el último rango válido y se muestra un mensaje.
- **A2. Sin datos en el periodo:** se muestran indicadores en cero y una leyenda de ausencia de movimientos.
- **A3. Usuario sin permiso:** el servidor deniega el acceso aunque la ruta se escriba directamente.

## 7. Correspondencia con los casos originales

| Caso original | Actores originales | Cobertura actual |
|---|---|---|
| Realizar pedido | Cliente | CU-CAT-01 y CU-CAT-02 |
| Consultar estado del pedido | Cliente | CU-CAT-03 |
| Gestionar inventario | Administrador | CU-INV-01, CU-INV-02 y CU-INV-03 |
| Asignar ruta de entrega | Administrador | CU-LOG-01 |
| Actualizar estado de entrega | Repartidor | CU-REP-01 |
| Registrar novedad de entrega | Repartidor | CU-REP-02 |

## 8. Trazabilidad

La relación entre requisitos funcionales, historias, casos de uso y verificaciones se detalla en [`docs/02-requirements/03-traceability-matrix.md`](../../02-requirements/03-traceability-matrix.md).

Los procesos operativos que desarrollan estos casos están en `docs/03-processes/`.
