# Proceso de autenticación y autorización

## 1. Propósito

Controlar el acceso al portal privado de Etherware, identificar al usuario y limitar las funciones según su rol. El portal público del Cliente no requiere autenticación.

## 2. Actores y roles

- **Administrador General**
- **Encargado de Bodega**
- **Coordinador Logístico**
- **Vendedor**
- **Repartidor**

## 3. Reglas del proceso

1. Solo los empleados internos acceden al portal privado.
2. El inicio de sesión solicita correo y contraseña.
3. Las contraseñas se almacenan con un hash seguro y una sal; nunca en texto plano.
4. Si el correo o la contraseña son incorrectos, se muestra un mensaje genérico.
5. La sesión se mantiene en el servidor y se cierra por inactividad.
6. Cada solicitud a una función privada verifica la sesión y el rol antes de ejecutar la operación.
7. El menú y los botones se adaptan al rol, pero la autorización real se valida en el servidor.
8. Un usuario desactivado no puede iniciar sesión ni conservar una sesión activa.

## 4. Flujo principal

```mermaid
flowchart TD
    A[Empleado ingresa correo y contraseña] --> B{¿Credenciales válidas?}
    B -- No --> C[Mostrar mensaje genérico]
    C --> A
    B -- Sí --> D[Crear sesión con usuario y rol]
    D --> E[Redirigir al dashboard]
    E --> F[Nueva solicitud a una función privada]
    F --> G{¿Sesión válida?}
    G -- No --> H[Redirigir al inicio de sesión]
    G -- Sí --> I{¿Rol autorizado?}
    I -- No --> J[Mostrar acceso denegado]
    I -- Sí --> K[Ejecutar la operación]
    K --> L[Registrar la acción si aplica]
```

## 5. Matriz de acceso por rol

| Función | Administrador General | Encargado de Bodega | Coordinador Logístico | Vendedor | Repartidor |
|---|---|---|---|---|---|
| Dashboard | Sí | No | No | No | No |
| Inventario | Sí | Sí | No | No | No |
| Pedidos y pagos | Sí | No | Sí | Sí | No |
| Entregas asignadas | Sí | No | Sí | No | Sí |
| CRM/Leads | Sí | No | No | Sí | No |
| Usuarios y roles | Sí | No | No | No | No |

## 6. Flujos alternativos

- **Sesión expirada:** se redirige al inicio de sesión conservando un mensaje informativo.
- **Acceso no autorizado:** se muestra un mensaje de acceso denegado y se registra el intento.
- **Usuario inactivo:** se rechaza el inicio de sesión.
- **Cierre de sesión:** se invalida la sesión y se redirige al portal público.

## 7. Trazabilidad

- Requisitos: RF-019, RNF-004, RNF-009, RNF-012.
- Historias: US-USR-01 a US-USR-03.
- Casos de uso: CU-USR-01, CU-USR-02.
