# Guía Definitiva de Presentación (Jurado / Demo Final)
**Ecosistema Completo: Lima Go!**

Este documento es tu guion maestro para el día de la presentación. Sigue estos pasos en orden para encender toda la arquitectura de software. Cada paso detalla no solo *qué* comando ejecutar, sino *por qué* lo hacemos, permitiéndote explicar al jurado la robustez de tu sistema.

---

## 🛠️ Fase 1: Encendido de la Infraestructura Base

### Paso 1: Base de Datos (La Fuente de la Verdad)
Antes de que cualquier código corra, la base de datos debe estar lista.
- **Acción:** Asegúrate de que tu servicio local de **PostgreSQL** esté encendido en el puerto `5432` y que la base de datos `limago_db` exista.
- **Explicación funcional:** *Aquí es donde persiste toda la información transaccional y maestras del negocio. Usamos PostgreSQL con la extensión PostGIS preparándolo para análisis espaciales complejos.*

### Paso 2: El Cerebro de IA (Microservicio Python)
- **Acción:** Abre tu **Terminal 1**, navega y ejecuta el servidor de Machine Learning.
  ```bash
  cd d:\lima-go\ml-service
  uvicorn main:app --port 8001
  ```
- **Explicación funcional al jurado:** *"Para asegurar escalabilidad, hemos separado la lógica pesada. Este microservicio en Python (FastAPI) simula nuestros modelos predictivos. Al encenderlo primero, garantizamos que cuando el orquestador principal despierte, la Inteligencia Artificial ya esté lista para responderle consultas de Demanda y ETA (Tiempos de llegada)."*

---

## ⚙️ Fase 2: El Core del Negocio

### Paso 3: El Orquestador Principal (Spring Boot)
- **Acción:** Abre tu IDE (IntelliJ IDEA o Eclipse), selecciona la clase `LimagoBackendApplication.java` y presiona **Run**. (Alternativa en consola: `mvn spring-boot:run`).
- **Explicación funcional al jurado:** *"Este es el corazón transaccional del sistema construido en Java 21 y Spring Boot. Se encarga de la seguridad (JWT), valida permisos, procesa los ingresos de datos de GPS y se comunica de manera síncrona vía HTTP con la IA de Python. Toda la seguridad del ecosistema se gestiona aquí."*
- **Validación visual:** Abre `http://localhost:8080/swagger-ui/index.html` para mostrarle al jurado que el backend está vivo y tiene documentación automática.

---

## 📱 Fase 3: Interfaz de Usuario y Omnicanalidad

### Paso 4: El Emulador Frontend (Canal USSD)
- **Acción:** Abre tu **Terminal 2** y levanta la interfaz gráfica.
  ```bash
  cd d:\lima-go\frontend-ussd
  python -m http.server 3000
  ```
- **Acción en Navegador:** Abre `http://localhost:3000` en pantalla completa.
- **Explicación funcional al jurado:** *"Nuestra plataforma es omnicanal. Para garantizar la Inclusión Digital en el transporte, creamos este simulador web que emula cómo interactuaría una persona desde un celular básico (feature phone) sin plan de datos, enviando números por USSD. El frontend, programado sin frameworks pesados, se conecta directamente a nuestras APIs seguras."*

---

## 🌍 Fase 4: Simulación de la Realidad (Prueba de Estrés)

Para que el jurado vea el sistema trabajando y no solo una base de datos vacía, encenderemos la ciudad.

### Paso 5: Darle vida a los Buses (Simulador GPS)
- **Acción:** Abre tu **Terminal 3**.
  ```bash
  cd d:\lima-go
  python tools/gps_simulator.py
  ```
- **Explicación funcional al jurado:** *"Para no tener buses vacíos en la demo, este script multihilo (multithreading) suplanta la identidad de la flota. Hace un login seguro contra el backend y empieza a disparar ráfagas de coordenadas GPS simulando buses moviéndose por las calles de Lima en tiempo real."*

### Paso 6: Generar Ruido Urbano (Simulador Ciudadano)
- **Acción:** Abre tu **Terminal 4**.
  ```bash
  cd d:\lima-go
  python tools/citizen_simulator.py
  ```
- **Explicación funcional al jurado:** *"Las ciudades no son estáticas. Este cuarto componente simula cientos de ciudadanos caminando por la ciudad enviando reportes colaborativos (choques, paraderos llenos). Esto alimenta nuestro sistema de Observabilidad y Alertas, demostrando que el backend soporta ingesta masiva y concurrente."*

---

## 🎬 Flujo de la Demostración (El Clímax)

Con todo encendido (Termianles 1, 3, 4 procesando texto, Tomcat corriendo, y el navegador en `localhost:3000`), ejecuta este flujo ante el jurado:

1. **Mostrar Omnicanalidad:** Ve a la pantalla del teléfono (`localhost:3000`).
2. **Llamar al Sistema:** Presiona en el teclado numérico `*777#` y luego el botón verde (Llamar).
3. **Flujo de Predicción:** 
   - Elige la Opción `1` (ETA).
   - Ingresa Ruta `1`.
   - Ingresa Paradero `5`.
   - **Remate ante el jurado:** *"Lo que acaba de pasar aquí es increíble: El celular hizo una petición a Java, Java validó la seguridad y le preguntó las variables físicas a Python. Python ejecutó el algoritmo penalizando por tráfico y clima, y devolvió el cálculo a Java, quien se lo entregó al celular. Todo en milisegundos."*
4. **Flujo de Escritura:** 
   - Elige la Opción `2` y reporta un accidente.
5. **Cierre:** Menciona cómo por la noche, el Job ETL (`etl_pipeline.py`) tomará todos esos datos para hacer la IA aún más inteligente al día siguiente. 

¡Éxitos en tu presentación! Tienes una arquitectura de clase mundial.
