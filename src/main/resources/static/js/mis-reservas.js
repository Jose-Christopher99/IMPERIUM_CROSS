
window.showToast = function (message, type = "success") {

    let toast =
        document.getElementById("toast-horarios") ||
        document.getElementById("toast-reservas") ||
        document.getElementById("toastNotif");

    // Si ninguno existe, crea uno global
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



/* ============================================================
   📌 FUNCIÓN GLOBAL cargarMisReservas
   ============================================================ */
window.cargarMisReservas = function () {

    fetch('/api/reservas/mis-reservas', { credentials: "include" })
        .then(r => r.json())
        .then(lista => {

            const cont = document.getElementById("mis-reservas-container");
            if (!cont) return;

            cont.innerHTML = "";

            if (!lista || lista.length === 0) {
                cont.innerHTML = `<p class="text-secondary">Aún no tienes reservas.</p>`;
                return;
            }

            const grupos = { hoy: [], mañana: [], proximas: [], pasadas: [] };

            const hoy = new Date();
            const mañana = new Date();
            mañana.setDate(hoy.getDate() + 1);

            lista.forEach(r => {
                const fecha = new Date(r.fecha);

                if (fecha.toDateString() === hoy.toDateString()) grupos.hoy.push(r);
                else if (fecha.toDateString() === mañana.toDateString()) grupos.mañana.push(r);
                else if (fecha > hoy) grupos.proximas.push(r);
                else grupos.pasadas.push(r);
            });

            function renderGrupo(titulo, items) {
                if (!items.length) return;
                cont.innerHTML += `<h4 class="mr-group-title">${titulo}</h4>`;
                items.forEach(r => cont.innerHTML += crearTarjetaReserva(r));
            }

            renderGrupo("HOY", grupos.hoy);
            renderGrupo("MAÑANA", grupos.mañana);
            renderGrupo("PRÓXIMAS", grupos.proximas);
            renderGrupo("PASADAS", grupos.pasadas);
        });
};


/* ============================================================
   🎴 TARJETA PREMIUM DE RESERVA
   ============================================================ */
function crearTarjetaReserva(r) {

    return `
        <div class="col-md-6 mr-item" id="res-${r.id}">
            <div class="mr-card" data-id="${r.id}">
                <div class="d-flex justify-content-between">

                    <div>
                        <h5 class="mr-title">${r.nombreClase}</h5>
                        <p class="mr-meta">${r.fecha} — ${r.horaInicio}</p>
                    </div>

                    <div class="d-flex flex-column gap-2">
                        <button class="btn mr-btn mr-btn-detail ver-detalle-btn" data-id="${r.id}">
                            Ver detalle
                        </button>
                        <button class="btn mr-btn mr-btn-cancel cancelar-reserva-btn" data-id="${r.id}">
                            Cancelar
                        </button>
                    </div>

                </div>
            </div>
        </div>
    `;
}


/* ============================================================
   🗑 CANCELAR RESERVA (GLOBAL)
   ============================================================ */
if (!window.__CANCEL_RESERVA_GLOBAL_BOUND) {
    window.__CANCEL_RESERVA_GLOBAL_BOUND = true;

    document.addEventListener("click", (e) => {

        if (!e.target.classList.contains("cancelar-reserva-btn")) return;

        const id = e.target.dataset.id;
        if (!id) return;

        document.activeElement?.blur();

        fetch(`/api/reservas/cancelar/${id}`, {
            method: "DELETE",
            credentials: "include"
        })
            .then(r => r.text())
            .then(resp => {

                if (resp === "OK") {

                    const card = document.getElementById(`res-${id}`);
                    if (card) {
                        card.classList.add("mr-remove");
                        setTimeout(() => card.remove(), 300);
                    }

                    if (window.__MODAL_DETALLE) {
                        window.__MODAL_DETALLE.hide();
                    }

                    showToast("Reserva cancelada correctamente", "success");
                    return;
                }

                if (resp === "NO_EXISTE") {
                    showToastReservas("La reserva ya no existe.", "error");
                    cargarMisReservas();
                    return;
                }

                showToastReservas("No se pudo cancelar la reserva.", "error");
            })
            .catch(() => showToastReservas("Error del servidor.", "error"));
    });
}


/* ============================================================
   🔍 VER DETALLE
   ============================================================ */
if (!window.__MIS_RESERVAS_DETALLE_BOUND) {
    window.__MIS_RESERVAS_DETALLE_BOUND = true;

    document.addEventListener("click", (e) => {

        if (!e.target.classList.contains("ver-detalle-btn")) return;

        const id = e.target.dataset.id;

        fetch(`/api/reservas/${id}`, { credentials: "include" })
            .then(r => r.json())
            .then(data => {

                if (!data) {
                    showToastReservas("No se pudo cargar la información.", "error");
                    return;
                }

                document.getElementById("det-clase").textContent = data.nombreClase;
                document.getElementById("det-fecha").textContent = data.fecha;
                document.getElementById("det-hora").textContent = `${data.horaInicio} - ${data.horaFin}`;
                document.getElementById("det-coach").textContent = `${data.coachNombre || ""} ${data.coachApellido || ""}`;
                document.getElementById("det-tipo").textContent = data.tipo;
                document.getElementById("det-capacidad").textContent = data.capacidad;

                document.getElementById("det-btn-cancelar").dataset.id = id;

                document.activeElement?.blur();

                window.__MODAL_DETALLE ||= new bootstrap.Modal(
                    document.getElementById("modalDetalleReserva")
                );

                window.__MODAL_DETALLE.show();
            });
    });
}
