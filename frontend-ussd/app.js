const screenContent = document.getElementById('screenContent');
const currentInput = document.getElementById('currentInput');
const inputLineContainer = document.getElementById('inputLineContainer');

// Constantes Backend
const API_URL = 'http://localhost:8080/api';
const EMAIL = 'ciudadano1@limago.pe';
const PASSWORD = 'password123';
let authToken = null;

// Maquina de Estados
let currentState = 'IDLE'; 
let typedBuffer = '';
let currentFlow = null; 
let memory = {}; // Para guardar variables entre pasos (ej. routeId)

// Sonidos (Opcional, simulado)
const beep = () => { /* Aqui podria ir un audio synth corto */ };

function typeChar(char) {
    beep();
    if (currentState === 'IDLE') {
        if (char === '*') {
            startPhone();
            typedBuffer = '*';
        }
    } else {
        typedBuffer += char;
    }
    updateInputDisplay();
}

function handleBack() {
    beep();
    if (typedBuffer.length > 0) {
        typedBuffer = typedBuffer.slice(0, -1);
        updateInputDisplay();
    }
}

function handleEnd() {
    beep();
    resetPhone();
}

function updateInputDisplay() {
    currentInput.innerText = typedBuffer;
}

function printScreen(text, showInput = true) {
    screenContent.innerText = text;
    if (showInput) {
        inputLineContainer.style.display = 'block';
    } else {
        inputLineContainer.style.display = 'none';
    }
    typedBuffer = '';
    updateInputDisplay();
}

function resetPhone() {
    currentState = 'IDLE';
    currentFlow = null;
    memory = {};
    printScreen('Ingresa *777# para iniciar.', true);
    typedBuffer = '';
    updateInputDisplay();
}

function startPhone() {
    currentState = 'DIALING';
    printScreen('', true);
}

// Inicializador (se ejecuta al cargar)
resetPhone();

// Manejo del boton verde "Llamar"
async function handleCall() {
    beep();
    
    // Si esta marcando para entrar al sistema
    if (currentState === 'DIALING' && typedBuffer === '*777#') {
        printScreen('Iniciando red...\nObteniendo token...', false);
        await login();
        showMainMenu();
        return;
    }

    // Procesamiento segun el estado del menu
    if (currentState === 'MAIN_MENU') {
        const option = typedBuffer;
        if (option === '1') {
            currentFlow = 'ETA';
            currentState = 'ETA_STEP_1';
            printScreen('¿Que ruta?\n1: Corredor Rojo\n2: Metropolitano');
        } else if (option === '2') {
            currentFlow = 'REPORT';
            currentState = 'REPORT_STEP_1';
            printScreen('¿Que ocurre?\n1: Choque\n2: Trafico\n3: Paradero lleno');
        } else if (option === '3') {
            currentFlow = 'ALERTS';
            await fetchAlerts();
        } else if (option === '4') {
            currentFlow = 'CATALOG';
            currentState = 'CATALOG_STEP_1';
            printScreen('Ingresa el ID de la ruta para ver paraderos:');
        } else {
            printScreen('Opcion no valida.\n' + getMainMenuText());
        }
        return;
    }

    // Flujo 1: ETA
    if (currentFlow === 'ETA') {
        if (currentState === 'ETA_STEP_1') {
            memory.routeId = typedBuffer;
            currentState = 'ETA_STEP_2';
            printScreen(`Ruta ${memory.routeId} OK.\nIngresa el ID de tu paradero actual:`);
        } else if (currentState === 'ETA_STEP_2') {
            memory.stopId = typedBuffer;
            await fetchETA(memory.routeId, memory.stopId);
        }
        return;
    }

    // Flujo 2: Reporte
    if (currentFlow === 'REPORT') {
        if (currentState === 'REPORT_STEP_1') {
            const types = {'1': 'ACCIDENT', '2': 'TRAFFIC_JAM', '3': 'STOP_CROWDED'};
            memory.type = types[typedBuffer] || 'ACCIDENT';
            currentState = 'REPORT_STEP_2';
            printScreen('Severidad:\n1: Leve\n2: Medio\n3: Alto');
        } else if (currentState === 'REPORT_STEP_2') {
            const severities = {'1': 'LOW', '2': 'MEDIUM', '3': 'HIGH'};
            memory.severity = severities[typedBuffer] || 'MEDIUM';
            await sendReport(memory.type, memory.severity);
        }
        return;
    }
    
    // Flujo 4: Catalogo
    if (currentFlow === 'CATALOG') {
        if (currentState === 'CATALOG_STEP_1') {
            await fetchStops(typedBuffer);
        }
        return;
    }
}

function getMainMenuText() {
    return 'LIMA GO!\nElige una opcion:\n1. ETA (IA)\n2. Reportar\n3. Ver Alertas\n4. Cat. Paraderos';
}

function showMainMenu() {
    currentState = 'MAIN_MENU';
    printScreen(getMainMenuText());
}

// ==========================================
// INTEGRACIONES HTTP (Llamadas a Spring Boot)
// ==========================================

async function login() {
    try {
        const response = await fetch(`${API_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email: EMAIL, password: PASSWORD })
        });
        const json = await response.json();
        if (json.success) {
            authToken = json.data.token;
        } else {
            printScreen('Error de red al iniciar.', false);
            setTimeout(resetPhone, 2000);
        }
    } catch (err) {
        printScreen('Sin conexion al Backend.', false);
        setTimeout(resetPhone, 2000);
    }
}

async function fetchETA(routeId, stopId) {
    printScreen('Consultando a la IA...', false);
    try {
        const response = await fetch(`${API_URL}/operations/eta?routeId=${routeId}&stopId=${stopId}`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const json = await response.json();
        
        if (json.success) {
            const eta = json.data.estimatedMinutes;
            const dist = json.data.distanceMeters;
            printScreen(`Bus (Placa ${json.data.vehiclePlate})\nDist: ${dist}m\nLlega en: ${eta} min.\n\n0 para volver.`, true);
            currentState = 'MAIN_MENU'; // Truco para que con un numero cualquiera vuelva a evaluar o reinicie
        } else {
            printScreen('Error: ' + json.message + '\n\n0 para volver.', true);
            currentState = 'MAIN_MENU';
        }
    } catch (err) {
        printScreen('Error de red.\n0 para volver.', true);
        currentState = 'MAIN_MENU';
    }
}

async function sendReport(type, severity) {
    printScreen('Enviando reporte...', false);
    try {
        const payload = {
            incidentType: type,
            title: "Reporte USSD",
            severity: severity,
            latitude: -12.05, // Coordenadas ficticias del centro de Lima
            longitude: -77.03
        };
        const response = await fetch(`${API_URL}/reports/incidents`, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify(payload)
        });
        const json = await response.json();
        
        if (json.success) {
            printScreen(`¡Gracias!\nReporte guardado con exito.\n\n0 para volver.`, true);
            currentState = 'MAIN_MENU';
        }
    } catch (err) {
        printScreen('Error al enviar.\n0 para volver.', true);
        currentState = 'MAIN_MENU';
    }
}

async function fetchAlerts() {
    printScreen('Buscando alertas...', false);
    try {
        const response = await fetch(`${API_URL}/reports/incidents/active`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const json = await response.json();
        
        if (json.success && json.data.length > 0) {
            const firstAlert = json.data[0];
            printScreen(`ALERTA ACTIVA:\n${firstAlert.title}\n(${firstAlert.incidentType})\n\n0 para volver.`, true);
        } else {
            printScreen(`Sin alertas activas en tu zona.\nTodo despejado.\n\n0 para volver.`, true);
        }
        currentState = 'MAIN_MENU';
    } catch (err) {
        printScreen('Error de red.\n0 para volver.', true);
        currentState = 'MAIN_MENU';
    }
}

async function fetchStops(routeId) {
    printScreen('Cargando catalogo...', false);
    try {
        const response = await fetch(`${API_URL}/routes/${routeId}/stops`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const json = await response.json();
        
        if (json.success && json.data.length > 0) {
            const stops = json.data.slice(0, 3); // Muestra max 3 por espacio
            let text = `Ruta ${routeId} Paraderos:\n`;
            stops.forEach((s, idx) => text += `${idx+1}. ${s.name}\n`);
            text += `\n0 para volver.`;
            printScreen(text, true);
        } else {
            printScreen(`Ruta vacia o no existe.\n\n0 para volver.`, true);
        }
        currentState = 'MAIN_MENU';
    } catch (err) {
        printScreen('Error de red.\n0 para volver.', true);
        currentState = 'MAIN_MENU';
    }
}
