# Proceso de gestión de leads

## 1. Propósito

Registrar clientes potenciales, evitar duplicados, segmentar el interés y facilitar el primer contacto por WhatsApp.

## 2. Actores

- **Vendedor:** registra, clasifica y contacta leads.
- **Administrador General:** supervisa la gestión comercial.
- **Cliente potencial:** proporciona sus datos en el catálogo o en un contacto directo.

## 3. Reglas del proceso

1. El teléfono de WhatsApp es el identificador lógico del lead y no puede duplicarse.
2. Un lead puede originarse en el catálogo, Instagram, un referido o un contacto local.
3. El estado inicial es **Nuevo**.
4. La segmentación usa zona (Norte, Centro o Sur) y temperatura de interés (Frío, Tibio o Caliente).
5. El contacto se realiza mediante un enlace `wa.me` con un mensaje prellenado; no se envían mensajes masivos.
6. Cada cambio de estado o clasificación registra el usuario y la fecha.
7. El lead puede convertirse en cliente cuando se registra un pedido.

## 4. Flujo principal

```mermaid
flowchart TD
    A[Cliente desde el catálogo o contacto manual] --> B[Vendedor ingresa el teléfono]
    B --> C{¿El teléfono existe?}
    C -- Sí --> D[Mostrar perfil e historial del lead]
    C -- No --> E[Crear lead en estado Nuevo]
    E --> F[Clasificar zona y temperatura]
    D --> F
    F --> G{¿Se realizará seguimiento?}
    G -- Sí --> H[Generar enlace de WhatsApp]
    H --> I[Vendedor envía el mensaje]
    I --> J[Registrar fecha de último contacto]
    G -- No --> K[Fin]
    J --> K
```

## 5. Flujos alternativos

- **Teléfono duplicado:** se muestra el lead existente y se evita crear otro registro.
- **Datos incompletos:** se solicitan nombre y teléfono como mínimo.
- **Lead sin interés:** se puede marcar como cerrado o descartado sin eliminarlo.
- **Cambio de zona o temperatura:** se registra la actualización para conservar el historial.

## 6. Pantallas relacionadas

- Lista de leads.
- Formulario de registro y edición.
- Filtros por zona y temperatura.
- Detalle del lead con botón de WhatsApp.

## 7. Trazabilidad

- Requisitos: RF-010, RF-011, RF-012.
- Historias: US-CRM-01 a US-CRM-03.
- Casos de uso: CU-CRM-01 y CU-CRM-02.
