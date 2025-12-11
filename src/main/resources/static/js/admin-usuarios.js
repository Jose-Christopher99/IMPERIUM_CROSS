console.log("admin-usuarios.js cargado ✔");

// ===============================================
// PREVENIR DOBLE CARGA
// ===============================================
if (window.__ADMIN_USUARIOS_LOADED__) {
    console.warn("admin-usuarios.js ya estaba cargado.");
}
window.__ADMIN_USUARIOS_LOADED__ = true;

// ===============================================
// FUNCIÓN PRINCIPAL – SE ACTIVA DESDE admin-panel.js
// ===============================================
window.initAdminUsuarios = function () {

    console.log("initAdminUsuarios ejecutado ✔");

    // -----------------------------------------------
    // 1) CAPTURAR ELEMENTOS
    // -----------------------------------------------
    const searchInput = document.getElementById("searchApple");
    const filtroEstadoEl = document.getElementById("filtro-estado");
    const chips = document.querySelectorAll(".ic-chip");
    const tabla = document.getElementById("lista-usuarios");

    if (!tabla) return;

    // -----------------------------------------------
    // 2) FILTRO PRINCIPAL
    // -----------------------------------------------
    function aplicarFiltros() {

        const term = (searchInput?.value || "").toLowerCase();
        const rolFiltro = document.querySelector(".ic-chip.active")?.dataset.filter;
        const estadoFiltro = filtroEstadoEl?.value;

        document.querySelectorAll("#lista-usuarios tr").forEach(row => {

            const texto = row.innerText.toLowerCase();
            const rol = row.dataset.rol;
            const estado = row.dataset.estado;

            let visible = true;

            if (!texto.includes(term)) visible = false;
            if (rolFiltro !== "todos" && rolFiltro !== rol) visible = false;
            if (estadoFiltro !== "" && estadoFiltro !== estado) visible = false;

            row.style.display = visible ? "" : "none";
        });

        pagina = 1;
        actualizarPaginacion();
    }

    // -----------------------------------------------
    // 3) EVENTOS DE FILTROS
    // -----------------------------------------------
    if (searchInput) searchInput.addEventListener("input", aplicarFiltros);

    chips.forEach(chip => {
        chip.addEventListener("click", () => {
            chips.forEach(c => c.classList.remove("active"));
            chip.classList.add("active");
            aplicarFiltros();
        });
    });

    if (filtroEstadoEl) filtroEstadoEl.addEventListener("change", aplicarFiltros);

    // -----------------------------------------------
    // 4) PAGINACIÓN
    // -----------------------------------------------
    let pagina = 1;
    const filasPorPagina = 6;

    function actualizarPaginacion() {

        const visibles = [...document.querySelectorAll("#lista-usuarios tr")]
            .filter(f => f.style.display !== "none");

        visibles.forEach((fila, i) => {
            fila.style.display =
                (i >= (pagina - 1) * filasPorPagina && i < pagina * filasPorPagina)
                    ? ""
                    : "none";
        });

        const numberEl = document.getElementById("pageNumber");
        if (numberEl) numberEl.textContent = pagina;
    }

    document.getElementById("nextPage")?.addEventListener("click", () => {
        const visibles = [...document.querySelectorAll("#lista-usuarios tr")]
            .filter(f => f.style.display !== "none");

        if (pagina * filasPorPagina < visibles.length) {
            pagina++;
            actualizarPaginacion();
        }
    });

    document.getElementById("prevPage")?.addEventListener("click", () => {
        if (pagina > 1) {
            pagina--;
            actualizarPaginacion();
        }
    });

    actualizarPaginacion();

    // -----------------------------------------------
    // 5) MODAL — REFRESCAR DATOS
    // -----------------------------------------------
    window.refrescarDatosModal = function (data) {

        document.getElementById("idUsuario").value = data.idUsuario;
        document.getElementById("idPersona").value = data.idPersona;
        document.getElementById("doc").value = data.documento || "";
        document.getElementById("tipoDoc").value = data.tipoDoc || "";
        document.getElementById("nombre").value = data.nombre || "";
        document.getElementById("apellidoP").value = data.apellidoP || "";
        document.getElementById("apellidoM").value = data.apellidoM || "";
        document.getElementById("telefono").value = data.telefono || "";
        document.getElementById("correo").value = data.correo || "";
        document.getElementById("rol").value = data.rol || "";
        document.getElementById("estadoUsuario").value = data.estadoUsuario;

        const info = document.getElementById("infoMembresia");
        if (!info) return;

        info.innerHTML = data.membresiaActiva
            ? `
        <div class="alert ${data.fechaPausa ? "alert-warning" : "alert-info"}">
            <b>${data.nombreMembresia}</b><br>
            Inicio: ${data.inicio}<br>
            Fin: ${data.fin}<br>
            Estado: <b>${data.fechaPausa ? "PAUSADA" : "ACTIVA"}</b>
        </div>`
            : `<p class="text-muted">Sin membresía activa.</p>`;

        document.getElementById("btnPausarMembresia").style.display =
            (data.membresiaActiva && !data.fechaPausa) ? "inline-block" : "none";

        document.getElementById("btnReactivarMembresia").style.display =
            (data.membresiaActiva && data.fechaPausa) ? "inline-block" : "none";

        document.getElementById("btnReactivarCuenta").style.display =
            (data.estadoUsuario === "false") ? "inline-block" : "none";
    };

    // -----------------------------------------------
    // 6) ABRIR MODAL DE EDICIÓN — FIX DEFINITIVO
    // -----------------------------------------------
    document.addEventListener("click", async (e) => {

        const btn = e.target.closest(".btn-editar-usuario");
        if (!btn) return;

        const id = btn.dataset.id;

        const res = await fetch(`/admin/usuarios/datos/${id}`);
        const data = await res.json();

        window.refrescarDatosModal(data);

        const modalEl = document.getElementById("modalEditarUsuario");

        // 🔥 MOVER MODAL AL BODY (si no se ha movido antes)
        if (!modalEl.dataset.moved) {
            document.body.appendChild(modalEl);
            modalEl.dataset.moved = "true";
        }

        // 🔥 LIMPIEZA PROFUNDA DE BACKDROPS
        document.querySelectorAll(".modal-backdrop").forEach(b => b.remove());
        document.body.classList.remove("modal-open");
        document.body.style.overflow = "";

        // 🔥 RECREAR INSTANCIA DEL MODAL SIEMPRE
        let modal = bootstrap.Modal.getInstance(modalEl);
        if (modal) modal.dispose();

        modal = new bootstrap.Modal(modalEl, {
            backdrop: true,
            keyboard: true
        });

        // 🔥 OCULTAR OVERLAY DEL DASHBOARD
        const overlay = document.querySelector(".dashboard-overlay");
        overlay?.classList.add("hide-overlay");

        // 🔥 RESTAURAR CUANDO SE CIERRE
        modalEl.addEventListener("hidden.bs.modal", () => {

            overlay?.classList.remove("hide-overlay");

            document.querySelectorAll(".modal-backdrop").forEach(b => b.remove());
            document.body.classList.remove("modal-open");
            document.body.style.overflow = "";

        }, { once: true });

        modal.show();
    });

    // -----------------------------------------------
    // 7) GUARDAR CAMBIOS
    // -----------------------------------------------
    document.addEventListener("click", async (e) => {

        const btn = e.target.closest("#btnGuardarCambios");
        if (!btn) return;

        const payload = {
            idUsuario: document.getElementById("idUsuario").value,
            idPersona: document.getElementById("idPersona").value,
            documento: document.getElementById("doc").value,
            tipoDoc: document.getElementById("tipoDoc").value,
            nombre: document.getElementById("nombre").value,
            apellidoP: document.getElementById("apellidoP").value,
            apellidoM: document.getElementById("apellidoM").value,
            telefono: document.getElementById("telefono").value,
            correo: document.getElementById("correo").value,
            rol: document.getElementById("rol").value,
            estadoUsuario: document.getElementById("estadoUsuario").value,
            nuevaContrasena: document.getElementById("nuevaContrasena").value || ""
        };

        const res = await fetch("/admin/usuarios/actualizar", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "X-Requested-With": "XMLHttpRequest"
            },
            body: JSON.stringify(payload)
        });

        mostrarMensaje(await res.text(), "success");

        const modal = bootstrap.Modal.getInstance(document.getElementById("modalEditarUsuario"));
        modal.hide();

        cargarContenido("/admin/usuarios");
    });

    // -----------------------------------------------
    // 8) PAUSAR / REACTIVAR
    // -----------------------------------------------
    document.addEventListener("click", async e => {

        const btn = e.target.closest("#btnPausarMembresia, #btnReactivarMembresia, #btnReactivarCuenta");
        if (!btn) return;

        const id = document.getElementById("idUsuario").value;

        let url = "";
        if (btn.id === "btnPausarMembresia") url = `/admin/usuarios/membresia/pausar/${id}`;
        if (btn.id === "btnReactivarMembresia") url = `/admin/usuarios/membresia/reactivar/${id}`;
        if (btn.id === "btnReactivarCuenta") url = `/admin/usuarios/reactivar/${id}`;

        const res = await fetch(url, {
            method: "POST",
            headers: { "X-Requested-With": "XMLHttpRequest" }
        });

        mostrarMensaje(await res.text(), "info");
        cargarContenido("/admin/usuarios");
    });

    // -----------------------------------------------
    // 9) TOGGLE ESTADO
    // -----------------------------------------------
    document.addEventListener("click", async e => {

        const btn = e.target.closest(".btn-toggle-usuario");
        if (!btn) return;

        const res = await fetch(`/admin/usuarios/toggle/${btn.dataset.id}`, {
            method: "POST",
            headers: { "X-Requested-With": "XMLHttpRequest" }
        });

        mostrarMensaje(await res.text(), "warning");
        cargarContenido("/admin/usuarios");
    });

    // -----------------------------------------------
    // 10) ELIMINAR USUARIO
    // -----------------------------------------------
    document.addEventListener("click", async e => {

        const btn = e.target.closest(".btn-eliminar-usuario");
        if (!btn) return;

        if (!confirm("¿Eliminar usuario?")) return;

        const res = await fetch(`/admin/usuarios/eliminar/${btn.dataset.id}`, {
            method: "POST",
            headers: { "X-Requested-With": "XMLHttpRequest" }
        });

        mostrarMensaje(await res.text(), "danger");
        cargarContenido("/admin/usuarios");
    });

};
