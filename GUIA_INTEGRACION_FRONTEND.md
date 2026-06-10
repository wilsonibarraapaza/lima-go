# Guía de Integración Backend-Frontend (MVP Lima Go!)

Este documento es la referencia oficial para el equipo de desarrollo Frontend (Web/Mobile) encargado de consumir los servicios de Lima Go!.

## 1. Conceptos Generales

### Base URL
Todos los servicios responden en la ruta base:
- Local: `http://localhost:8080`
- Prod: `https://api.limago.pe` (Por definir)

### Formato de Respuesta Universal
El backend siempre envuelve las respuestas (incluso los errores manejados) en este formato estándar:
```json
{
  "success": true, 
  "message": "Mensaje descriptivo",
  "data": { ... } // Payload real (Objeto o Lista)
}
```

### Autenticación (JWT)
Todas las rutas (excepto login/registro) están protegidas.
1. Se debe llamar a `POST /api/auth/login`.
2. Se extrae el `token` del objeto `data`.
3. Se debe inyectar en todas las peticiones posteriores en los Headers:
   `Authorization: Bearer <tu_token_aqui>`

---

## 2. Diccionario de APIs Core

### Módulo: Seguridad y Autenticación
*   **POST** `/api/auth/login`
    *   **Body:** `{ "email": "...", "password": "..." }`
    *   **Data Return:** `token`, `expiresIn`, `userSummary` (id, roles).
*   **GET** `/api/auth/me`
    *   **Data Return:** Información detallada del perfil del usuario logueado.

### Módulo: Catálogo Geográfico
*   **GET** `/api/districts`
    *   **Data Return:** Lista de distritos donde opera el servicio.
*   **GET** `/api/routes`
    *   **Data Return:** Lista de todas las rutas (Ej. Corredor Rojo, Metropolitano).
*   **GET** `/api/routes/{id}/stops`
    *   **Data Return:** Lista de paraderos en orden para dibujar la línea de ruta en un mapa.

### Módulo: Operaciones y Tiempo Real
*   **POST** `/api/operations/vehicle-locations` *(Usado por el App de Conductores)*
    *   **Body:** `{ "vehicleId": 1, "latitude": -12.0, "longitude": -77.0, "speedKmh": 45 }`
*   **GET** `/api/operations/eta?routeId=1&stopId=5` *(Usado por el App de Ciudadanos)*
    *   **Data Return:** `estimatedMinutes`, `distanceMeters`, `vehiclePlate`. (Consultado en tiempo real a la Inteligencia Artificial).

### Módulo: Reportes y Alertas
*   **POST** `/api/reports/incidents` *(Usado por el App de Ciudadanos)*
    *   **Body:** `{ "incidentType": "ACCIDENT", "severity": "HIGH", "latitude": -12.0, "longitude": -77.0, "title": "Choque" }`
*   **GET** `/api/reports/incidents/active` *(Usado por el Dashboard Admin)*
    *   **Data Return:** Lista de incidentes críticos geolocalizados para mostrar en un mapa de control.

### Módulo: Administración del Sistema
*   **GET** `/api/admin/parameters`
    *   **Data Return:** Configuración global del sistema.
*   **PUT** `/api/admin/parameters/{key}`
    *   **Body:** `{ "value": "nuevo_valor" }` (Ej: Cambiar el precio del pasaje en caliente).

---

## 3. Notas para el Frontend
- **Manejo de Errores (HTTP 4xx y 5xx):** Si el servidor devuelve un 400 o 500, el formato será diferente: `{"code": "...", "message": "..."}`. El frontend debe interceptar esto y mostrar un Toast/Snackbar al usuario.
- **Paginación:** Las listas maestras muy largas en el futuro implementarán paginación (parámetros `page` y `size`). Por ahora, el MVP devuelve listas completas.
- **Documentación Viva:** Recuerda que la fuente de verdad siempre será **Swagger**. Ve a `http://localhost:8080/swagger-ui/index.html` para probar las llamadas en vivo.
