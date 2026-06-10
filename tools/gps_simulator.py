import time
import random
import requests
import threading

# ==========================================
# CONFIGURACION PRINCIPAL
# ==========================================
LOGIN_URL = "http://localhost:8080/api/auth/login"
BASE_URL = "http://localhost:8080/api/operations/vehicle-locations"

# Credenciales para obtener el token automaticamente
EMAIL = "admin@limago.pe"
PASSWORD = "password123"

def get_auth_token():
    print(f"Autenticando con {EMAIL}...")
    response = requests.post(LOGIN_URL, json={"email": EMAIL, "password": PASSWORD})
    if response.status_code == 200:
        token = response.json().get("data", {}).get("token")
        if token:
            print("Token obtenido exitosamente.\n")
            return token
    print(f"Error al autenticar: {response.status_code} - {response.text}")
    return None

# Autenticacion inicial
TOKEN = get_auth_token()
if not TOKEN:
    print("Saliendo del simulador. Asegurate que la API este corriendo y las credenciales sean correctas.")
    exit(1)

headers = {
    "Authorization": f"Bearer {TOKEN}",
    "Content-Type": "application/json"
}

# Lista de vehiculos a simular en paralelo (vehicleId, routeId, lat_inicial, lon_inicial)
VEHICLES_TO_SIMULATE = [
    {"vehicleId": 1, "routeId": 1, "lat": -12.0255, "lon": -76.9189, "name": "Corredor-Ate"},
    {"vehicleId": 2, "routeId": 1, "lat": -12.0496, "lon": -76.9427, "name": "Corredor-Mayorazgo"},
    {"vehicleId": 3, "routeId": 2, "lat": -12.0883, "lon": -77.0251, "name": "Metro-Masias"},
    {"vehicleId": 4, "routeId": 2, "lat": -12.0975, "lon": -77.0263, "name": "Metro-Canaval"},
    {"vehicleId": 5, "routeId": 2, "lat": -12.1189, "lon": -77.0287, "name": "Metro-Benavides"}
]

def simulate_movement(lat, lon, speed_kmh):
    # Simula movimiento aleatorio corto para mantenerlos en la ruta
    delta_lon = (random.random() - 0.6) * 0.0005 * (speed_kmh / 40.0) 
    delta_lat = (random.random() - 0.5) * 0.0001
    return lat + delta_lat, lon + delta_lon

def vehicle_worker(vehicle_data):
    v_id = vehicle_data["vehicleId"]
    r_id = vehicle_data["routeId"]
    name = vehicle_data["name"]
    current_lat = vehicle_data["lat"]
    current_lon = vehicle_data["lon"]
    
    print(f"[{name}] Hilo iniciado para Vehiculo {v_id}...")
    
    while True:
        try:
            # Velocidad aleatoria entre 10 y 60 km/h simulando trafico
            speed = random.uniform(10.0, 60.0) 
            
            # Calcular nueva posicion
            current_lat, current_lon = simulate_movement(current_lat, current_lon, speed)
            
            payload = {
                "vehicleId": v_id,
                "routeId": r_id,
                "latitude": round(current_lat, 6),
                "longitude": round(current_lon, 6),
                "speedKmh": round(speed, 2)
            }
            
            # Enviar al backend
            response = requests.post(BASE_URL, json=payload, headers=headers)
            
            if response.status_code in [200, 201]:
                print(f"[{name}] -> OK: {payload['speedKmh']} km/h")
            elif response.status_code == 403:
                print(f"[{name}] -> ERROR 403: ¡Token JWT invalido o expirado!")
                break
            else:
                print(f"[{name}] -> ERROR: {response.status_code} - {response.text}")
                
            # Esperar entre 3 y 6 segundos para variar la frecuencia
            time.sleep(random.uniform(3.0, 6.0))
            
        except Exception as e:
            print(f"[{name}] Excepcion en el hilo: {e}")
            time.sleep(5)

if __name__ == "__main__":
    print("Iniciando Simulador Multi-Hilo de Lima Go!...")
    
    threads = []
    
    # Crear y arrancar un hilo por cada vehiculo
    for v_data in VEHICLES_TO_SIMULATE:
        t = threading.Thread(target=vehicle_worker, args=(v_data,))
        t.daemon = True # Permite que el script termine al hacer Ctrl+C
        threads.append(t)
        t.start()
        
    try:
        # Mantener el hilo principal vivo
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        print("\nSimulacion multi-hilo detenida por el usuario.")
