from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import math
import random

app = FastAPI(
    title="Lima Go! ML Inference API",
    description="Microservicio de Inteligencia Artificial para prediccion de ETA",
    version="1.0.0"
)

# Modelo de entrada (Request)
class EtaPredictionRequest(BaseModel):
    routeId: int
    stopId: int
    vehicleLat: float
    vehicleLon: float
    stopLat: float
    stopLon: float
    currentSpeedKmh: float
    timeOfDay: str = "18:00"
    weatherConditions: str = "CLEAR"

# Modelo de salida (Response)
class EtaPredictionResponse(BaseModel):
    estimatedMinutes: int
    distanceMeters: float
    confidenceScore: float
    modelVersion: str

def calculate_distance(lat1, lon1, lat2, lon2):
    # Distancia Euclidiana simple (MVP)
    # 1 grado = ~111.32 km
    dLat = lat2 - lat1
    dLon = lon2 - lon1
    return math.sqrt(dLat**2 + dLon**2) * 111.32 * 1000 # en metros

@app.post("/predict/eta", response_model=EtaPredictionResponse)
def predict_eta(request: EtaPredictionRequest):
    """
    Simula la inferencia de un modelo de Machine Learning complejo.
    """
    distance_m = calculate_distance(
        request.vehicleLat, request.vehicleLon,
        request.stopLat, request.stopLon
    )
    
    # Preprocesamiento de variables (Features)
    speed = request.currentSpeedKmh if request.currentSpeedKmh > 0 else 20.0
    
    # Base ETA basado en fisica
    base_time_hours = (distance_m / 1000) / speed
    base_minutes = base_time_hours * 60
    
    # -----------------------------------------------------
    # MAGIA DEL MACHINE LEARNING (Simulada)
    # -----------------------------------------------------
    ml_penalty = 1.0 # Multiplicador por defecto
    
    # El modelo "aprendio" que a las 6 PM el trafico es denso
    if request.timeOfDay.startswith("18") or request.timeOfDay.startswith("19"):
        ml_penalty += 0.4
        
    # El modelo "aprendio" que la lluvia afecta el frenado
    if request.weatherConditions == "RAIN":
        ml_penalty += 0.2
        
    # Variabilidad residual del modelo (ruido gaussiano)
    noise = random.uniform(0.9, 1.1)
    
    # Prediccion final
    final_minutes = base_minutes * ml_penalty * noise
    
    return EtaPredictionResponse(
        estimatedMinutes=max(1, int(round(final_minutes))),
        distanceMeters=round(distance_m, 2),
        confidenceScore=round(random.uniform(0.85, 0.98), 2),
        modelVersion="xgboost-eta-v2.1.0"
    )

# Modelo de Demanda (Request)
class DemandPredictionRequest(BaseModel):
    routeId: int
    dayOfWeek: str = "LUNES"
    timeOfDay: str = "08:00"
    weatherConditions: str = "CLEAR"
    specialEvent: bool = False

# Modelo de Demanda (Response)
class DemandPredictionResponse(BaseModel):
    expectedPassengers: int
    recommendedBuses: int
    confidenceScore: float
    modelVersion: str

@app.post("/predict/demand", response_model=DemandPredictionResponse)
def predict_demand(request: DemandPredictionRequest):
    """
    Simula la inferencia de un modelo de Machine Learning para proyeccion de demanda.
    """
    # Base de pasajeros por hora para una ruta estandar
    base_passengers = 500
    
    # Factor por Dia de la Semana
    if request.dayOfWeek in ["SABADO", "DOMINGO"]:
        base_passengers *= 0.6  # Menos gente el fin de semana
    
    # Factor por Hora del dia
    hour = int(request.timeOfDay.split(":")[0])
    if hour in [7, 8, 18, 19]:
        base_passengers *= 2.5  # Hora punta
    elif hour in [22, 23, 0, 1, 2, 3, 4]:
        base_passengers *= 0.2  # Madrugada
        
    # Factor Clima
    if request.weatherConditions == "RAIN":
        base_passengers *= 0.8  # Menos gente sale si llueve fuerte
        
    # Factor Evento Especial (ej: Partido de Peru)
    if request.specialEvent:
        base_passengers *= 1.5
        
    # Ruido estadistico
    noise = random.uniform(0.9, 1.1)
    
    final_passengers = int(base_passengers * noise)
    
    # Capacidad promedio de un bus articulado = 120 pasajeros
    buses_needed = math.ceil(final_passengers / 120.0)
    
    return DemandPredictionResponse(
        expectedPassengers=final_passengers,
        recommendedBuses=buses_needed,
        confidenceScore=round(random.uniform(0.88, 0.96), 2),
        modelVersion="randomforest-demand-v1.0"
    )

if __name__ == "__main__":
    import uvicorn
    # Inicia el servidor en el puerto 8001
    uvicorn.run(app, host="0.0.0.0", port=8001)
