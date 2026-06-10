# Guía Rápida de Ejecución: Ecosistema Lima Go! Backend MVP

Esta guía detalla el orden exacto de los pasos que debes seguir cada vez que quieras encender el ecosistema completo del backend de **Lima Go!** en tu entorno local para pruebas o demostraciones.

---

## 📋 Requisitos Previos
Antes de iniciar, asegúrate de tener encendidos/instalados los siguientes servicios:
1. **PostgreSQL** corriendo en el puerto `5432`.
2. **Java 21** (Para Spring Boot).
3. **Python 3.9+** (Para el microservicio de IA y simuladores).

---

## 🚀 Paso 1: Levantar el "Cerebro" (Microservicio de Inteligencia Artificial)

El Backend core (Java) depende de este microservicio para calcular los ETA y proyectar la demanda, por lo que debe encenderse **antes** o al mismo tiempo.

1. Abre una nueva terminal.
2. Navega a la carpeta del microservicio:
   ```bash
   cd d:\lima-go\ml-service
   ```
3. *(Opcional, solo la primera vez)* Instala las dependencias:
   ```bash
   pip install -r requirements.txt
   ```
4. Inicia el servidor FastAPI en el puerto 8001:
   ```bash
   uvicorn main:app --port 8001 --reload
   ```
   > **Verificación:** Si abres `http://localhost:8001/docs` en tu navegador, deberías ver la interfaz de Swagger de la IA.

---

## ☕ Paso 2: Levantar el Orquestador (Spring Boot Backend)

Este es el servidor principal que orquesta la base de datos, la seguridad JWT y las reglas de negocio.

1. Abre el proyecto `limago-backend` en tu IDE (ej. IntelliJ IDEA).
2. Busca la clase principal: `LimagoBackendApplication.java`.
3. Dale clic derecho y selecciona **"Run"**.
   > **Verificación:** Revisa la consola del IDE. Al final debe decir `Tomcat started on port 8080`. Puedes confirmarlo abriendo `http://localhost:8080/swagger-ui/index.html`.

---

## 🚦 Paso 3: Encender la Ciudad (Simuladores Dinámicos)

Si vas a probar el Dashboard o las APIs, necesitarás que haya "vida" en el sistema (buses moviéndose e incidentes reportándose). Abre dos terminales independientes para esto:

### A. Simulador de Flota (Buses GPS)
1. En una nueva terminal, navega a la raíz: `cd d:\lima-go`
2. Ejecuta el script:
   ```bash
   python tools/gps_simulator.py
   ```
   *Esto iniciará 5 hilos de buses virtuales enviando su GPS cada 5 segundos al servidor Java.*

### B. Simulador de Ciudadanos (Ruido Urbano)
1. En otra terminal nueva, navega a la raíz: `cd d:\lima-go`
2. Ejecuta el script:
   ```bash
   python tools/citizen_simulator.py
   ```
   *Esto iniciará 3 ciudadanos virtuales generando reportes de tráfico o accidentes cada ~30 segundos.*

---

## 🌙 Mantenimiento: Ejecutar el Pipeline ETL (Job Nocturno)

Si necesitas demostrar cómo el modelo de IA "aprende" o simplemente quieres refrescar las estadísticas del Data Lake, puedes ejecutar manualmente el simulador ETL. **No necesitas dejarlo corriendo siempre**.

1. Abre una terminal.
2. Ejecuta:
   ```bash
   python tools/etl_pipeline.py
   ```
   *El script extraerá datos de la base de datos, simulará un entrenamiento y publicará un modelo actualizado.*

---

## 🛠️ Pruebas en Postman (Tips Rápidos)

- Las credenciales por defecto del usuario administrador son:
  - **Email:** `admin@limago.pe`
  - **Password:** `password123`
- Siempre haz una petición `POST` a `http://localhost:8080/api/auth/login` primero para obtener el Token.
- Copia el token (sin comillas) y colócalo en la pestaña **Authorization -> Bearer Token** de las demás peticiones de tu Colección de Postman.
