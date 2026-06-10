const API = '';
let apartments = [];
let reservations = [];

const alertBox = document.getElementById('alertBox');

function showAlert(message, type = 'success') {
    alertBox.innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">${message}<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`;
}

async function request(url, options = {}) {
    const response = await fetch(API + url, {
        headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
        ...options
    });

    if (!response.ok) {
        let errorMessage = 'Error en la operacion';
        try {
            const error = await response.json();
            errorMessage = error.error || JSON.stringify(error.details) || errorMessage;
        } catch (_) {}
        throw new Error(errorMessage);
    }

    if (response.status === 204) {
        return null;
    }
    return response.json();
}

function formToJson(form) {
    const data = Object.fromEntries(new FormData(form).entries());
    Object.keys(data).forEach(key => {
        if (data[key] === '') data[key] = null;
    });
    return data;
}

function euro(value) {
    return new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' }).format(value || 0);
}

function badge(text) {
    let cls = 'secondary';
    if (['DISPONIBLE', 'CONFIRMADA', 'COMPLETADA', 'RESUELTA'].includes(text)) cls = 'success';
    if (['OCUPADO', 'EN_PROCESO', 'ALTA'].includes(text)) cls = 'warning';
    if (['MANTENIMIENTO', 'URGENTE', 'ABIERTA', 'LIMPIEZA_PENDIENTE'].includes(text)) cls = 'danger';
    return `<span class="badge text-bg-${cls} badge-status">${text}</span>`;
}

async function loadDashboard() {
    const data = await request('/api/dashboard');
    const cards = [
        ['Apartamentos', data.totalApartments],
        ['Disponibles', data.availableApartments],
        ['Ocupados', data.occupiedApartments],
        ['Limpieza pendiente', data.pendingCleaningApartments],
        ['Mantenimiento', data.maintenanceApartments],
        ['Reservas activas', data.activeReservations],
        ['Limpiezas pendientes', data.pendingCleanings],
        ['Incidencias abiertas', data.openIncidents]
    ];
    document.getElementById('dashboard').innerHTML = cards.map(([label, value]) => `
        <div class="col-6 col-md-3 col-xl-2">
            <div class="card stat-card"><div class="card-body">
                <div class="text-muted small">${label}</div>
                <div class="stat-value">${value}</div>
            </div></div>
        </div>
    `).join('');
}

async function loadApartments() {
    apartments = await request('/api/apartamentos');
    document.getElementById('apartmentsTable').innerHTML = apartments.map(a => `
        <tr>
            <td>${a.id}</td><td>${a.name}</td><td>${a.city}</td><td>${a.capacity}</td><td>${euro(a.pricePerNight)}</td><td>${badge(a.status)}</td>
            <td><button class="btn btn-sm btn-outline-danger" onclick="deleteApartment(${a.id})">Eliminar</button></td>
        </tr>
    `).join('');
    fillApartmentSelects();
}

function fillApartmentSelects() {
    const options = apartments.map(a => `<option value="${a.id}">${a.name} - ${a.city}</option>`).join('');
    ['reservationApartment', 'cleaningApartment', 'incidentApartment'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.innerHTML = options;
    });
}

async function loadReservations() {
    reservations = await request('/api/reservas');
    document.getElementById('reservationsTable').innerHTML = reservations.map(r => `
        <tr>
            <td>${r.id}</td><td>${r.apartment?.name || '-'}</td><td>${r.customerName}</td><td>${r.checkInDate} / ${r.checkOutDate}</td><td>${badge(r.status)}</td><td>${euro(r.totalPrice)}</td>
            <td>
                <button class="btn btn-sm btn-outline-success" onclick="changeReservationStatus(${r.id}, 'FINALIZADA')">Finalizar</button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteReservation(${r.id})">Eliminar</button>
            </td>
        </tr>
    `).join('');
    fillReservationSelects();
}

function fillReservationSelects() {
    const options = reservations.map(r => `<option value="${r.id}">Reserva ${r.id} - ${r.customerName}</option>`).join('');
    const guestReservation = document.getElementById('guestReservation');
    const cleaningReservation = document.getElementById('cleaningReservation');
    if (guestReservation) guestReservation.innerHTML = options;
    if (cleaningReservation) cleaningReservation.innerHTML = `<option value="">Sin reserva asociada</option>${options}`;
}

async function loadGuests() {
    const guests = await request('/api/huespedes');
    document.getElementById('guestsTable').innerHTML = guests.map(g => `
        <tr>
            <td>${g.id}</td><td>${g.reservation?.id || '-'}</td><td>${g.firstName} ${g.lastName}</td><td>${g.identityDocument}</td><td>${g.nationality || '-'}</td>
            <td><button class="btn btn-sm btn-outline-danger" onclick="deleteGuest(${g.id})">Eliminar</button></td>
        </tr>
    `).join('');
}

async function loadCleaningTasks() {
    const tasks = await request('/api/limpiezas');
    document.getElementById('cleaningTable').innerHTML = tasks.map(t => `
        <tr>
            <td>${t.id}</td><td>${t.apartment?.name || '-'}</td><td>${t.cleaningDate}</td><td>${badge(t.status)}</td><td>${t.assignedStaff || '-'}</td>
            <td>
                <button class="btn btn-sm btn-outline-success" onclick="changeCleaningStatus(${t.id}, 'COMPLETADA')">Completar</button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteCleaning(${t.id})">Eliminar</button>
            </td>
        </tr>
    `).join('');
}

async function loadIncidents() {
    const incidents = await request('/api/incidencias');
    document.getElementById('incidentsTable').innerHTML = incidents.map(i => `
        <tr>
            <td>${i.id}</td><td>${i.apartment?.name || '-'}</td><td>${i.title}</td><td>${badge(i.priority)}</td><td>${badge(i.status)}</td>
            <td>
                <button class="btn btn-sm btn-outline-success" onclick="changeIncidentStatus(${i.id}, 'RESUELTA')">Resolver</button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteIncident(${i.id})">Eliminar</button>
            </td>
        </tr>
    `).join('');
}

async function reloadAll() {
    await loadDashboard();
    await loadApartments();
    await loadReservations();
    await loadGuests();
    await loadCleaningTasks();
    await loadIncidents();
}

document.getElementById('apartmentForm').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const data = formToJson(e.target);
        data.capacity = Number(data.capacity);
        data.pricePerNight = Number(data.pricePerNight);
        await request('/api/apartamentos', { method: 'POST', body: JSON.stringify(data) });
        e.target.reset();
        showAlert('Apartamento creado correctamente');
        await reloadAll();
    } catch (err) { showAlert(err.message, 'danger'); }
});

document.getElementById('reservationForm').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const data = formToJson(e.target);
        data.apartmentId = Number(data.apartmentId);
        data.numberOfGuests = Number(data.numberOfGuests);
        await request('/api/reservas', { method: 'POST', body: JSON.stringify(data) });
        e.target.reset();
        showAlert('Reserva creada. El precio total se ha calculado automaticamente.');
        await reloadAll();
    } catch (err) { showAlert(err.message, 'danger'); }
});

document.getElementById('guestForm').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const data = formToJson(e.target);
        data.reservationId = Number(data.reservationId);
        await request('/api/huespedes', { method: 'POST', body: JSON.stringify(data) });
        e.target.reset();
        showAlert('Huesped creado correctamente');
        await reloadAll();
    } catch (err) { showAlert(err.message, 'danger'); }
});

document.getElementById('cleaningForm').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const data = formToJson(e.target);
        data.apartmentId = Number(data.apartmentId);
        if (data.reservationId) data.reservationId = Number(data.reservationId);
        await request('/api/limpiezas', { method: 'POST', body: JSON.stringify(data) });
        e.target.reset();
        showAlert('Tarea de limpieza creada correctamente');
        await reloadAll();
    } catch (err) { showAlert(err.message, 'danger'); }
});

document.getElementById('incidentForm').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const data = formToJson(e.target);
        data.apartmentId = Number(data.apartmentId);
        await request('/api/incidencias', { method: 'POST', body: JSON.stringify(data) });
        e.target.reset();
        showAlert('Incidencia creada correctamente');
        await reloadAll();
    } catch (err) { showAlert(err.message, 'danger'); }
});

async function deleteApartment(id) { await safeAction(() => request(`/api/apartamentos/${id}`, { method: 'DELETE' }), 'Apartamento eliminado'); }
async function deleteReservation(id) { await safeAction(() => request(`/api/reservas/${id}`, { method: 'DELETE' }), 'Reserva eliminada'); }
async function deleteGuest(id) { await safeAction(() => request(`/api/huespedes/${id}`, { method: 'DELETE' }), 'Huesped eliminado'); }
async function deleteCleaning(id) { await safeAction(() => request(`/api/limpiezas/${id}`, { method: 'DELETE' }), 'Limpieza eliminada'); }
async function deleteIncident(id) { await safeAction(() => request(`/api/incidencias/${id}`, { method: 'DELETE' }), 'Incidencia eliminada'); }
async function changeReservationStatus(id, status) { await safeAction(() => request(`/api/reservas/${id}/estado?status=${status}`, { method: 'PATCH' }), 'Reserva finalizada y limpieza generada automaticamente'); }
async function changeCleaningStatus(id, status) { await safeAction(() => request(`/api/limpiezas/${id}/estado?status=${status}`, { method: 'PATCH' }), 'Limpieza completada y apartamento disponible'); }
async function changeIncidentStatus(id, status) { await safeAction(() => request(`/api/incidencias/${id}/estado?status=${status}`, { method: 'PATCH' }), 'Incidencia resuelta'); }

async function safeAction(action, okMessage) {
    try {
        await action();
        showAlert(okMessage);
        await reloadAll();
    } catch (err) { showAlert(err.message, 'danger'); }
}

reloadAll().catch(err => showAlert(err.message, 'danger'));
