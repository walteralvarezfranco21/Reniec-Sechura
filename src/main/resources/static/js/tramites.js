let pasoActual = 1;
let modalInstanciaPasos;

document.getElementById('btnAbrirModalPasos').addEventListener('click', function() {
    pasoActual = 1;
    const hoy = new Date();
    const [año, mes, dia] = [hoy.getFullYear(), String(hoy.getMonth() + 1).padStart(2, '0'), String(hoy.getDate()).padStart(2, '0')];
    document.getElementById('fechaCita').setAttribute('min', `${año}-${mes}-${dia}`);
    
    document.querySelectorAll('.option-card').forEach(card => card.classList.remove('selected'));
    ['idTipoTramiteGuardado', 'nombreTipoTramiteGuardado', 'selectHora', 'fechaCita'].forEach(id => document.getElementById(id).value = "");
    ['selectOficina', 'fechaCita', 'selectHora'].forEach(id => document.getElementById(id).classList.remove('is-invalid'));
    document.getElementById('errorPaso1').classList.add('d-none');

    actualizarInterfazPasos();
    modalInstanciaPasos = new bootstrap.Modal(document.getElementById('modalTramiteAccesible'));
    modalInstanciaPasos.show();
});

function seleccionarTramite(id, nombre, elemento) {
    document.getElementById('idTipoTramiteGuardado').value = id;
    document.getElementById('nombreTipoTramiteGuardado').value = nombre;
    document.getElementById('errorPaso1').classList.add('d-none');
    document.querySelectorAll('.option-card').forEach(card => card.classList.remove('selected'));
    elemento.classList.add('selected');
    setTimeout(() => cambiarPaso(1), 250);
}

function validarYAvance(inc) {
    if (inc === 1) {
        if (pasoActual === 1 && !document.getElementById('idTipoTramiteGuardado').value) { document.getElementById('errorPaso1').classList.remove('d-none'); return; }
        if (pasoActual === 2 && !document.getElementById('selectOficina').value) { document.getElementById('selectOficina').classList.add('is-invalid'); return; }
        else document.getElementById('selectOficina').classList.remove('is-invalid');
    }
    cambiarPaso(inc);
}

function cambiarPaso(inc) { pasoActual += inc; actualizarInterfazPasos(); }

function actualizarInterfazPasos() {
    ['paso1', 'paso2', 'paso3'].forEach((p, i) => document.getElementById(p).classList.toggle('d-none', (i + 1) !== pasoActual));
    const btnAtras = document.getElementById('btnAtras'), btnSiguiente = document.getElementById('btnSiguiente'), btnFinalizar = document.getElementById('btnFinalizar');
    
    ['dot1', 'dot2', 'dot3'].forEach((d, i) => document.getElementById(d).className = (i + 1) === pasoActual ? "step-badge active" : "step-badge bg-light text-secondary");
    
    if (pasoActual === 1) { document.getElementById('tituloPaso').innerText = "Paso 1: Selección de Trámite"; btnAtras.classList.add('invisible'); btnSiguiente.classList.add('d-none'); btnFinalizar.classList.add('d-none'); }
    else if (pasoActual === 2) { document.getElementById('tituloPaso').innerText = "Paso 2: Asignación de Dependencia"; btnAtras.classList.remove('invisible'); btnSiguiente.classList.remove('d-none'); btnFinalizar.classList.add('d-none'); }
    else { document.getElementById('tituloPaso').innerText = "Paso 3: Reserva de Agenda Cita"; btnAtras.classList.remove('invisible'); btnSiguiente.classList.add('d-none'); btnFinalizar.classList.remove('d-none'); }
}

document.getElementById('formAsistenteTramite').addEventListener('submit', function(e) {
    e.preventDefault();
    const [f, h] = [document.getElementById('fechaCita'), document.getElementById('selectHora')];
    if (!f.value || !h.value) { if(!f.value) f.classList.add('is-invalid'); if(!h.value) h.classList.add('is-invalid'); return; }
    
    const payload = { idTipoTramite: parseInt(document.getElementById('idTipoTramiteGuardado').value), idOficina: parseInt(document.getElementById('selectOficina').value), fecha: f.value, hora: h.value };
    
    fetch('/api/tramites/registrar-completo', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
    .then(res => res.json())
    .then(data => {
        if(data.exito) {
            if(modalInstanciaPasos) modalInstanciaPasos.hide();
            document.getElementById('lblExitoTicket').innerText = data.codigo || "#REF-" + Math.floor(1000 + Math.random() * 9000);
            document.getElementById('lblExitoTramite').innerText = document.getElementById('nombreTipoTramiteGuardado').value;
            document.getElementById('lblExitoFechaHora').innerText = `${f.value.split('-').reverse().join(' / ')} a las ${h.value}`;
            
            const tr = document.createElement('tr');
            tr.innerHTML = `<td class="ps-4 fw-bold text-primary">${document.getElementById('lblExitoTicket').innerText}</td><td class="fw-semibold">${document.getElementById('lblExitoTramite').innerText}</td><td class="text-secondary">${f.value.split('-').reverse().join(' / ')}</td><td class="pe-4 text-center"><span class="badge bg-warning text-dark px-3 py-2 fw-bold rounded-2 shadow-sm"><i class="bi bi-hourglass-split me-1"></i> EN EVALUACIÓN</span></td>`;
            document.getElementById('tablaTramitesCuerpo').insertBefore(tr, document.getElementById('tablaTramitesCuerpo').firstChild);
            new bootstrap.Modal(document.getElementById('modalExitoCita')).show();
        } else alert("Error: " + data.mensaje);
    });
    
});
document.addEventListener('DOMContentLoaded', () => {
    const nombre = sessionStorage.getItem('usuarioNombre');
    const display = document.getElementById('nombreUsuarioDisplay');
    
    if (nombre && display) { // Agregamos 'display' por seguridad
        display.innerText = nombre.toUpperCase();
    } else if (display) {
        display.innerText = "Usuario Visitante";
    }
});