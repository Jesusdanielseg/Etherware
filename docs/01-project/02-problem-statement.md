# Planteamiento del problema

## 1. Contexto

Fresitas comercializa productos de repostería y requiere atender pedidos provenientes de redes sociales, WhatsApp y clientes presenciales. La captación de clientes, la validación de pagos, el control de inventario y la coordinación de entregas se realizan con herramientas separadas, lo que dificulta mantener una visión común del negocio.

## 2. Problema

La información operativa está fragmentada entre mensajes, hojas de cálculo y registros manuales. Esto genera:

- Dificultad para saber qué productos están disponibles y cuáles están agotados.
- Pérdida de seguimiento de pedidos y pagos pendientes.
- Riesgo de errores al descontar existencias o al asignar entregas.
- Falta de indicadores confiables para la toma de decisiones.
- Acceso desigual a la información según el rol de cada persona.

## 3. Necesidades identificadas

1. Un catálogo público que muestre los productos y permita armar un pedido.
2. Un flujo de checkout que envíe el pedido por WhatsApp con los datos precargados.
3. Un módulo de inventario que distinga productos vendibles e insumos y controle sus movimientos.
4. Un módulo de pedidos y entregas que valide pagos, asigne repartidores y siga los estados.
5. Un CRM básico para registrar leads, segmentarlos y contactarlos.
6. Un dashboard con indicadores de ventas, inventario y entregas.
7. Autenticación y autorización para el personal interno según cinco roles.
8. Reportes de inventario y costos en formato PDF.

## 4. Usuarios afectados

- **Cliente:** necesita consultar productos y realizar pedidos de forma sencilla.
- **Vendedor:** necesita registrar pedidos, validar comprobantes y gestionar prospectos.
- **Encargado de Bodega:** necesita controlar movimientos y existencias.
- **Coordinador Logístico:** necesita asignar y supervisar entregas.
- **Repartidor:** necesita consultar sus entregas y reportar novedades.
- **Administrador General:** necesita supervisar la operación y administrar usuarios.

## 5. Riesgos y supuestos

- La validación de pagos se realiza manualmente; no se integrará una pasarela automática en el alcance actual.
- Las cantidades de inventario y de pedido se manejan como números enteros.
- Los productos vendibles y los insumos son conceptos distintos y deben registrarse por separado.
- El catálogo público no exige registro de cliente.
- La generación de reportes PDF y la exportación a Excel se implementarán con las librerías que se definan en la fase técnica.
- Los indicadores exactos del dashboard se confirmarán durante el diseño de la interfaz y las consultas.

## 6. Resultado esperado

Una aplicación web responsive que centralice catálogo, pedidos, pagos, inventario, entregas, leads y usuarios, con información consistente y acceso diferenciado por rol.
