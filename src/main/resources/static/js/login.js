// Inicializamos variables globales
let modalSaludoInstancia;
let modalCamaraInstancia;
let flujoStreamCamara = null;

// Inicializar instancias de Bootstrap al cargar el DOM
document.addEventListener('DOMContentLoaded', () => {
    // Asegúrate de que los IDs en tu HTML coincidan exactamente con estos
    const modalSaludoEl = document.getElementById('modalSaludo');
    const modalCamaraEl = document.getElementById('modalCamara');
    
    if (modalSaludoEl) modalSaludoInstancia = new bootstrap.Modal(modalSaludoEl);
    if (modalCamaraEl) modalCamaraInstancia = new bootstrap.Modal(modalCamaraEl);
});

async function procesarValidacionDni(event) {
    if (event) event.preventDefault();
    
    const dniIngresado = document.getElementById('txtDni').value;
    const lblNombre = document.getElementById('lblNombreCiudadano');
    
    if (!dniIngresado) {
        alert("Por favor ingrese un DNI");
        return;
    }
    
    lblNombre.innerText = "Buscando información...";
    modalSaludoInstancia.show();

    try {
        // Usamos POST con JSON, es el estándar más seguro y menos propenso a errores
        const response = await fetch(`/api/auth/login?dni=${encodeURIComponent(dniIngresado)}`, {
            method: 'POST',
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json'
            }
        });

        if (!response.ok) {
            throw new Error("DNI no encontrado o error en servidor");
        }

        const data = await response.json();
        
        // Ajusta 'datosPersonales' según la estructura real de tu objeto de respuesta
        const persona = data.datosPersonales || data; 
        
        const nombreReal = persona.nombres || "Ciudadano";
        const apellidoReal = persona.apellidos || "";
        
        lblNombre.innerText = "Hola, " + nombreReal + " " + apellidoReal;
        
    } catch (error) {
        console.error("Error en validación:", error);
        lblNombre.innerText = "Error: DNI no registrado o error de conexión";
    }
}

function abrirCamaraFacial() {
    modalSaludoInstancia.hide();
    modalCamaraInstancia.show();

    const elementoVideo = document.getElementById('webcam');
    
    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
        navigator.mediaDevices.getUserMedia({ video: true })
        .then(stream => {
            flujoStreamCamara = stream;
            elementoVideo.srcObject = stream;
        })
        .catch(err => {
            console.error("Error al acceder a la cámara:", err);
            alert("No se pudo acceder a la cámara. Verifique los permisos del navegador.");
        });
    } else {
        alert("Tu navegador no soporta acceso a la cámara.");
    }
}

function apagarCamaraYSalir() {
    if (flujoStreamCamara) {
        flujoStreamCamara.getTracks().forEach(t => t.stop());
        flujoStreamCamara = null;
    }
    modalCamaraInstancia.hide();
}

function finalizarAutenticacion() {
    // 1. Apagar cámara
    if (flujoStreamCamara) {
        flujoStreamCamara.getTracks().forEach(t => t.stop());
        flujoStreamCamara = null;
    }
    
    // 2. Cerrar modal
    modalCamaraInstancia.hide();
    
    // 3. Redirigir al panel de trámites
    window.location.href = "/tramites"; 
}