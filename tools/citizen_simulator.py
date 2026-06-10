import time
import random
import requests
import threading

# ==========================================
# CONFIGURACION PRINCIPAL
# ==========================================
LOGIN_URL = "http://localhost:8080/api/auth/login"
BASE_URL = "http://localhost:8080/api/reports/incidents"

# Credenciales de ciudadano para obtener el token
EMAIL = "ciudadano1@limago.pe"
PASSWORD = "password123"

def get_auth_token():
    print(f"Autenticando Ciudadano {EMAIL}...")
    response = requests.post(LOGIN_URL, json={"email": EMAIL, "password": PASSWORD})
    if response.status_code == 200:
        token = response.json().get("data", {}).get("token")
        if token:
            print("Token ciudadano obtenido exitosamente.\n")
            return token
    print(f"Error al autenticar: {response.status_code} - {response.text}")
    return None

TOKEN = get_auth_token()
if not TOKEN:
    print("Saliendo del simulador. Revisa las credenciales.")
    exit(1)

headers = {
    "Authorization": f"Bearer {TOKEN}",
    "Content-Type": "application/json"
}

# Configuracion de los tipos de incidentes
INCIDENT_TYPES = ["ACCIDENT", "TRAFFIC_JAM", "ROAD_CLOSURE", "STOP_CROWDED", "MAINTENANCE"]
SEVERITY_LEVELS = ["LOW", "MEDIUM", "HIGH", "CRITICAL"]

# Rango geografico aproximado de Lima (Ate - San Isidro - Miraflores)
LAT_MIN, LAT_MAX = -12.1300, -12.0100
LON_MIN, LON_MAX = -77.0500, -76.9000

def citizen_worker(citizen_id):
    name = f"Ciudadano-{citizen_id}"
    print(f"[{name}] Caminando por la ciudad...")
    
    while True:
        try:
            # Los ciudadanos reportan con menos frecuencia que los buses (cada 15-40 segundos)
            time.sleep(random.uniform(15.0, 40.0))
            
            i_type = random.choice(INCIDENT_TYPES)
            severity = random.choice(SEVERITY_LEVELS)
            lat = random.uniform(LAT_MIN, LAT_MAX)
            lon = random.uniform(LON_MIN, LON_MAX)
            
            titles = {
                "ACCIDENT": "Choque vehicular en la avenida",
                "TRAFFIC_JAM": "Congestion pesada, autos detenidos",
                "ROAD_CLOSURE": "Calle bloqueada por obras",
                "STOP_CROWDED": "Mucha gente esperando el bus",
                "MAINTENANCE": "Semaforo malogrado"
            }
            
            payload = {
                "incidentType": i_type,
                "title": titles[i_type],
                "description": f"Reporte generado automaticamente por {name}",
                "severity": severity,
                "latitude": round(lat, 6),
                "longitude": round(lon, 6)
            }
            
            # Enviar reporte al backend
            response = requests.post(BASE_URL, json=payload, headers=headers)
            
            if response.status_code in [200, 201]:
                print(f"[{name}] -> Reporte Enviado OK: {i_type} ({severity})")
            else:
                print(f"[{name}] -> ERROR al enviar reporte: {response.status_code} - {response.text}")
                
        except Exception as e:
            print(f"[{name}] Excepcion en el hilo: {e}")
            time.sleep(5)

if __name__ == "__main__":
    print("Iniciando Simulador de Ruido Urbano (Ciudadanos) de Lima Go!...")
    
    threads = []
    
    # Simular 3 ciudadanos paseando por Lima y reportando cosas
    NUM_CITIZENS = 3
    for i in range(1, NUM_CITIZENS + 1):
        t = threading.Thread(target=citizen_worker, args=(i,))
        t.daemon = True
        threads.append(t)
        t.start()
        
    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        print("\nSimulacion de ciudadanos detenida.")
