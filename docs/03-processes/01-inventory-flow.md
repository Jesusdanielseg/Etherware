# Proceso de inventario

## 1. Propósito

Definir cómo se registran los movimientos de productos e insumos, cómo se actualiza el stock y cómo se generan las alertas y los reportes de inventario.

## 2. Actores

- **Encargado de Bodega:** registra movimientos y revisa alertas.
- **Administrador General:** consulta existencias y genera reportes.
- **Sistema:** valida cantidades, actualiza stock y genera alertas.

## 3. Reglas del proceso

1. Los **productos** son artículos vendibles; los **insumos** son materiales de elaboración o empaque. Se registran por separado.
2. Las cantidades de inventario son números enteros mayores que cero.
3. Cada movimiento indica tipo (Entrada, Salida o Devolución), producto o insumo, cantidad, usuario, fecha y hora.
4. El stock se actualiza de forma inmediata dentro de la misma transacción del movimiento.
5. Si el movimiento no se puede completar, el stock no cambia.
6. Cuando el stock es menor o igual al mínimo configurado, se genera una alerta visible en el panel y en el dashboard. No se envían correos automáticos.
7. El reporte de inventario incluye fecha y hora de generación y conserva los datos del momento de la consulta.
8. El acceso a los movimientos y reportes depende del rol del usuario.

## 4. Flujo principal

1. El Encargado de Bodega abre el panel de inventario.
2. Selecciona un producto o insumo y el tipo de movimiento.
3. Ingresa la cantidad entera y, si lo desea, una nota.
4. El sistema valida los datos y comprueba que la operación sea posible.
5. Se registra el movimiento y se recalcula el stock.
6. El sistema compara el nuevo stock con el mínimo configurado.
7. Si el stock está por debajo del mínimo, muestra la alerta correspondiente.
8. El usuario confirma el movimiento o genera un reporte.

```mermaid
flowchart TD
    A[Panel de inventario] --> B[Seleccionar producto o insumo]
    B --> C[Seleccionar tipo de movimiento]
    C --> D[Ingresar cantidad entera]
    D --> E{¿Datos válidos?}
    E -- No --> F[Mostrar mensaje de error]
    F --> D
    E -- Sí --> G[Registrar movimiento en transacción]
    G --> H[Actualizar stock]
    H --> I{¿Stock menor o igual al mínimo?}
    I -- Sí --> J[Mostrar alerta de stock bajo]
    I -- No --> K[Mostrar confirmación]
    J --> K
    K --> L{¿Generar reporte?}
    L -- Sí --> M[Filtrar por fecha y categoría]
    M --> N[Generar PDF con fecha y hora]
    L -- No --> O[Fin]
    N --> O
```

## 5. Flujos alternativos

- **Cantidad inválida:** el sistema rechaza valores vacíos, negativos o decimales.
- **Stock insuficiente:** en una salida, se informa la cantidad disponible y no se registra el movimiento.
- **Error de base de datos:** se revierte la transacción y se muestra un mensaje general.
- **Sin resultados en el reporte:** se informa que no hay datos para el filtro seleccionado.

## 6. Pantallas relacionadas

- Panel de inventario.
- Formulario de movimiento.
- Lista de productos e insumos.
- Alertas de stock bajo.
- Reporte de inventario.

## 7. Trazabilidad

- Requisitos: RF-001, RF-002, RF-003, RF-004, RF-018.
- Historias: US-INV-01 a US-INV-04.
- Casos de uso: CU-INV-01, CU-INV-02 y CU-INV-03.
