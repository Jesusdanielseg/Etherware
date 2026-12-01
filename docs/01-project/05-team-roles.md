# Roles y organización del equipo

## 1. Equipo

El proyecto es desarrollado por **Jesús Daniel Seguanes Arias**, quien asume las responsabilidades de análisis, documentación, diseño, implementación, pruebas y control de versiones.

## 2. Responsabilidades

| Área | Responsabilidades |
|---|---|
| **Análisis y documentación** | Levantar requisitos, historias de usuario, procesos, casos de uso y criterios de aceptación. |
| **Diseño** | Definir arquitectura, modelo de datos, navegación, interfaces y reglas de negocio. |
| **Implementación** | Construir el frontend, el backend Java, el acceso a datos y los reportes. |
| **Calidad** | Diseñar y ejecutar pruebas funcionales, de validación y de integración. |
| **Control de versiones** | Mantener commits descriptivos, ramas de trabajo y documentación del estado del proyecto. |

## 3. Organización del trabajo

El trabajo se organiza de forma incremental:

1. Se prioriza un conjunto pequeño de requisitos y se documenta su alcance.
2. Se diseñan los cambios de datos, interfaz y lógica.
3. Se implementa una parte funcional completa y se prueba.
4. Se revisa el resultado contra los criterios de aceptación.
5. Se registra el avance en Git con un commit atómico y se actualiza la documentación cuando cambia una decisión.

## 4. Acuerdos de trabajo

- Cada cambio debe tener un objetivo claro y un alcance acotado.
- No se considera terminada una funcionalidad si no incluye validaciones y pruebas.
- Las decisiones relevantes se registran en `docs/12-decisions/`.
- Los requisitos, historias y casos de uso deben mantener trazabilidad.
- No se versionan credenciales, archivos generados ni dependencias locales.
- Los nombres de variables, clases, métodos y paquetes siguen las convenciones acordadas.

## 5. Definición de terminado

Una tarea se considera terminada cuando:

- Cumple el requisito o la historia de usuario asociada.
- Incluye validaciones de entrada y mensajes de error comprensibles.
- Fue probada con datos válidos e inválidos.
- La documentación relacionada está actualizada.
- El cambio está registrado en Git con un mensaje descriptivo.
