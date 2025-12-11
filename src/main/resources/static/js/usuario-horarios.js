
window.showToast = function (message, type = "success") {

    let toast =
        document.getElementById("toast-horarios") ||
        document.getElementById("toast-reservas") ||
        document.getElementById("toastNotif");

    // Si ninguno existe, se crea uno global
    if (!toast) {
        toast = document.createElement("div");
        toast.id = "toastNotif";
        toast.className = "toast-notif";
        document.body.appendChild(toast);
    }

    toast.textContent = message;
    toast.className = `toast-notif ${type}`;

    toast.style.opacity = "1";
    toast.style.transform = "translateY(0)";

    setTimeout(() => {
        toast.style.opacity = "0";
        toast.style.transform = "translateY(20px)";
    }, 3500);
};

// ============================================================
// 🔥 FIX: Alias usado por código antiguo (evita errores)
// ============================================================

function showToastHorarios(message, type = "info") {
    if (typeof window.showToast === "function") {
        return window.showToast(message, type);
    }
    alert(message);
}


// ============================================================
// VARIABLES GLOBALES
// ============================================================
window.claseSeleccionadaID ??= null;
window.claseSeleccionadaDatos ??= null;


// ============================================================
// EVENTOS PRINCIPALES
// ============================================================
if (!window.__RESERVAS_EVENT_BOUND) {
    window.__RESERVAS_EVENT_BOUND = true;

    document.addEventListener("click", (e) => {

        // RESERVAR
        if (e.target.classList.contains("reservar-btn")) {

            const idClase = e.target.dataset.id;
            window.claseSeleccionadaID = idClase;

            const card = e.target.closest(".schedule-card");
            if (!card)
                return showToastHorarios("Error cargando la clase.", "error");

            const nombreClase = card.querySelector(".schedule-title")?.textContent ?? "—";
            const horario = card.querySelector(".schedule-meta span:nth-child(1)")?.textContent ?? "—";
            const coach = card.querySelector(".schedule-meta span:nth-child(2)")?.textContent ?? "—";

            window.claseSeleccionadaDatos = { nombreClase, horario, coach };

            document.getElementById("conf-clase").textContent = nombreClase;
            document.getElementById("conf-hora").textContent = horario;
            document.getElementById("conf-coach").textContent = coach;

            document.activeElement?.blur();

            window.__MODAL_CONFIRM ||= new bootstrap.Modal(
                document.getElementById("modalConfirmarReserva")
            );

            window.__MODAL_CONFIRM.show();
        }


        // VER DETALLE
        if (e.target.classList.contains("ver-detalle-btn")) {

            const idReserva = e.target.dataset.id;

            fetch(`/api/reservas/${idReserva}`, { credentials: "include" })
                .then(r => r.json())
                .then(data => {

                    if (!data) {
                        showToastHorarios("No se pudo cargar la información.", "error");
                        return;
                    }

                    document.getElementById("det-clase").textContent = data.nombreClase;
                    document.getElementById("det-fecha").textContent = data.fecha;
                    document.getElementById("det-hora").textContent = `${data.horaInicio} - ${data.horaFin}`;
                    document.getElementById("det-coach").textContent =
                        `${data.coachNombre || ""} ${data.coachApellido || ""}`;
                    document.getElementById("det-tipo").textContent = data.tipo;
                    document.getElementById("det-capacidad").textContent = data.capacidad;

                    document.getElementById("det-btn-cancelar").dataset.id = idReserva;

                    document.activeElement?.blur();

                    window.__MODAL_DETALLE ||= new bootstrap.Modal(
                        document.getElementById("modalDetalleReserva")
                    );

                    window.__MODAL_DETALLE.show();
                });
        }

    });
}


// ============================================================
// CONFIRMAR RESERVA
// ============================================================
if (!window.__BTN_CONFIRM_EVENT_BOUND) {
    window.__BTN_CONFIRM_EVENT_BOUND = true;

    document.addEventListener("click", (e) => {

        if (!e.target.matches("#btn-confirmar-reserva"))
            return;

        if (!window.claseSeleccionadaID) {
            showToastHorarios("Error: ID no encontrada.", "error");
            return;
        }

        fetch(`/api/reservas/crear/${window.claseSeleccionadaID}`, {
            method: "POST",
            credentials: "include"
        })
            .then(r => r.text())
            .then(resp => {

                window.__MODAL_CONFIRM?.hide();

                if (resp === "OK") {
                    showToast("Reserva registrada correctamente", "success");

                    // 🔥 Recarga doble para asegurar UI actualizada
                    setTimeout(() => {
                        if (typeof cargarHorarios === "function") {
                            cargarHorarios();
                            setTimeout(() => cargarHorarios(), 300);
                        }
                    }, 60);

                    return;
                }

                // ❗ MESSAGES ESPECÍFICOS
                if (resp === "YA_RESERVADA")
                    showToastHorarios("Ya reservaste esta clase.", "info");
                else if (resp === "SIN_CUPOS")
                    showToastHorarios("No hay cupos disponibles.", "error");
                else if (resp === "SIN_MEMBRESIA")
                    showToastHorarios("Tu membresía no está activa.", "error");
                else
                    showToastHorarios("No se pudo completar la reserva.", "error");
            });
    });
}


// ============================================================
// CARGAR HORARIOS
// ============================================================
window.cargarHorarios ??= function () {

    fetch('/api/clases', { credentials: "include" })
        .then(r => r.json())
        .then(clases => {

            const dias = ['Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado', 'Domingo'];

            dias.forEach(d => {
                const cont = document.getElementById("container-" + d);
                if (cont)
                    cont.innerHTML = "";
            });

            function hora(h) {
                return h ? h.substring(0, 5) : "";
            }

            clases.forEach(c => {

                const partes = c.fecha.split('-');
                const fechaLocal = new Date(partes[0], partes[1] - 1, partes[2]);
                const dia = fechaLocal.toLocaleString("es-PE", { weekday: "long" });
                const diaCap = dia.charAt(0).toUpperCase() + dia.slice(1);

                const cont = document.getElementById("container-" + diaCap);
                if (!cont)
                    return;

                const coach = c.coachNombre ? `${c.coachNombre} ${c.coachApellido ?? ""}` : "—";
                const cupos = `${c.reservasActuales} / ${c.capacidad}`;
                const lleno = c.reservasActuales >= c.capacidad;

                if (!c.estado) {
                    cont.innerHTML += generarCardHorario(c, coach, cupos,
                        `<button class="btn btn-secondary w-100" disabled>Inactiva</button>`, hora);
                    return;
                }

                if (lleno) {
                    cont.innerHTML += generarCardHorario(c, coach, cupos,
                        `<button class="btn btn-outline-secondary w-100" disabled>Lleno</button>`, hora);
                    return;
                }

                fetch(`/api/reservas/estado/${c.id}`, { credentials: "include" })
                    .then(r => r.json())
                    .then(reservado => {

                        let boton = reservado
                            ? `<button class="btn btn-reservada w-100" disabled>Reservada</button>`
                            : `<button class="btn btn-reservar reservar-btn w-100" data-id="${c.id}">Reservar</button>`;

                        cont.innerHTML += generarCardHorario(c, coach, cupos, boton, hora);
                    });
            });
        });
};


// ============================================================
// CARD HORARIO
// ============================================================
window.generarCardHorario ??= function (c, coach, cupos, boton, horaFmt) {

    return `
        <div class="schedule-card">

            <div class="schedule-info">
                <h4 class="schedule-title">${c.nombre}</h4>

                <div class="schedule-meta">
                    <span><i class="bi bi-clock"></i> ${horaFmt(c.horaInicio)} - ${horaFmt(c.horaFin)}</span>
                    <span><i class="bi bi-person"></i> ${coach}</span>
                    <span class="cupos-text"><i class="bi bi-people"></i> ${cupos}</span>
                </div>

                <p class="schedule-sub">${c.tipo}</p>
            </div>

            <div class="schedule-right">
                <span class="badge-status ${c.estado ? "badge-activa" : "badge-inactiva"}">
                    ${c.estado ? "Activa" : "Inactiva"}
                </span>

                <div class="mt-2">${boton}</div>
            </div>

        </div>
    `;
};
