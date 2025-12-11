
// CLICK GLOBAL — carga secciones AJAX solo de elementos .load-section
document.addEventListener("click", (e) => {
    const link = e.target.closest(".load-section");
    if (!link)
        return;

    e.preventDefault();

    const url = link.dataset.url + "?v=" + Date.now();

    activarSidebar(link.dataset.url);
    cargarContenido(url);
});

// ======================================================
// ELIMINAR BACKDROPS DE BOOTSTRAP
// ======================================================
function limpiarBackdrops() {
    document.body.classList.remove("modal-open");
    document.body.style.removeProperty("overflow");

    document.querySelectorAll(".modal-backdrop").forEach(b => b.remove());
}

// ======================================================
// FUNCIÓN PRINCIPAL: CARGAR CONTENIDO AJAX
// ======================================================
function cargarContenido(url) {

    if (!url.includes("?v=")) {
        url += "?v=" + Date.now();
    }

    fetch(url, { headers: { "X-Requested-With": "XMLHttpRequest" } })
        .then(res => res.text())
        .then(async (html) => {

            limpiarBackdrops();

            const cont = document.getElementById("contenido-dinamico");
            cont.innerHTML = html;

            // -----------------------------------------------
            // CARGA DE SCRIPTS DINÁMICOS SEGÚN LA SECCIÓN
            // -----------------------------------------------

            // ---------- PRODUCTOS ----------
            if (url.includes("/admin/productos/nuevo") ||
                url.includes("/admin/productos/editar")) {

                await cargarScriptUnico("/js/admin-productos-form.js");

            } else if (url.includes("/admin/productos")) {

                await cargarScriptUnico("/js/admin-productos.js");
            }

            // ---------- PEDIDOS ----------
            if (url.includes("/admin/pedidos")) {

                await cargarScriptUnico("/js/admin-pedidos.js");

                if (window.initAdminPedidos)
                    window.initAdminPedidos();
            }

            // ---------- USUARIOS ----------
            if (url.includes("/admin/usuarios")) {

                await cargarScriptUnico("/js/admin-usuarios.js");

                if (window.initAdminUsuarios)
                    window.initAdminUsuarios();
            }

            // ---------- DASHBOARD ----------
            if (url.includes("/admin/dashboard")) {

                await cargarScriptUnico("/js/dashboard-admin.js");
            }

            // ---------- PROMOCIONES ----------
            if (url.includes("/admin/promociones")) {

                const main = document.querySelector(".dashboard-main");
                const shell = document.querySelector(".dashboard-shell");

                main.classList.add("promos-full");
                shell.classList.add("promos-full");

                await cargarScriptUnico("/js/admin-promociones.js");

            } else {
                // Restaurar estilo cuando NO es promociones
                document.querySelector(".dashboard-main")?.classList.remove("promos-full");
                document.querySelector(".dashboard-shell")?.classList.remove("promos-full");
            }

            // ---------- CLASES ----------
            if (url.includes("/admin/clases")) {

                await cargarScriptUnico("/js/admin-clases.js");

                if (window.initAdminClases)
                    window.initAdminClases();
            }

            // Activaciones globales luego de cada carga
            activarSubmitAjax();
            activarGlowGlobal();
        });
}

// ======================================================
// CARGAR SCRIPT SIN DUPLICADOS
// ======================================================
function cargarScriptUnico(src) {
    return new Promise(resolve => {

        document.querySelectorAll(`script[data-src="${src}"]`).forEach(s => s.remove());

        const script = document.createElement("script");
        script.src = src + "?v=" + Date.now();
        script.defer = true;
        script.setAttribute("data-src", src);
        script.onload = resolve;

        document.body.appendChild(script);
    });
}

// ======================================================
// SUBMIT AJAX PARA FORMULARIOS
// ======================================================
function activarSubmitAjax() {

    const forms = document.querySelectorAll("#contenido-dinamico form");

    forms.forEach(form => {

        // Estos formularios tienen su propio AJAX
        if (form.id === "form-producto" || form.id === "form-promocion")
            return;

        form.addEventListener("submit", (e) => {
            e.preventDefault();

            const fd = new FormData(form);

            fetch(form.action, {
                method: form.method || "POST",
                body: fd,
                headers: {"X-Requested-With": "XMLHttpRequest"}
            })
                    .then(r => r.text())
                    .then(html => {

                        limpiarBackdrops();

                        const cont = document.getElementById("contenido-dinamico");
                        cont.innerHTML = html;

                        activarSubmitAjax();
                        activarGlowGlobal();

                        // Recarga funciones de la tabla usuarios
                        if (window.initAdminUsuarios && html.includes("tabla-usuarios")) {
                            window.initAdminUsuarios();
                        }
                    });
        });
    });
}

// ======================================================
// EFECTO GLOW GLOBAL
// ======================================================
document.addEventListener("mousemove", (e) => {
    document.querySelectorAll(".glow-item").forEach(el => {
        const r = el.getBoundingClientRect();
        const x = ((e.clientX - r.left) / r.width) * 100;
        const y = ((e.clientY - r.top) / r.height) * 100;

        el.style.setProperty("--mouse-x", `${x}%`);
        el.style.setProperty("--mouse-y", `${y}%`);
    });
});

function activarGlowGlobal() {
    const selectors = [
        ".dashboard-card",
        ".ic-summary-card",
        ".ic-table-shell",
        ".ic-admin-header",
        ".ic-form-shell",
        ".ic-search-container",
        ".modal-content",
        ".btn",
        ".form-control"
    ];

    selectors.forEach(sel => {
        document.querySelectorAll(sel).forEach(el => el.classList.add("glow-item"));
    });
}

// ======================================================
// MOSTRAR MENSAJES INTERNOS
// ======================================================
window.mostrarMensaje = function (texto, tipo = "success") {

    const cont = document.getElementById("ic-alert-container");
    if (!cont)
        return;

    const id = "ic-msg-" + Date.now();

    cont.innerHTML = `
        <div id="${id}" class="alert alert-${tipo} alert-dismissible fade show shadow-sm" role="alert">
            ${texto}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;

    setTimeout(() => document.getElementById(id)?.remove(), 4000);
};

// ======================================================
// ACTIVAR LINK DEL SIDEBAR (resaltar en rojo)
// ======================================================
document.addEventListener("click", function (e) {

    const link = e.target.closest(".sidebar-link");
    if (!link) return;

    // ✔ Evita AJAX en enlaces normales (Inicio, etc)
    if (link.classList.contains("no-ajax")) return;

    e.preventDefault();

    const destino = link.dataset.url || link.getAttribute("href");

    activarSidebar(destino);
    cargarContenido(destino);
});

// ======================================================
// FUNCIÓN QUE ACTIVA EL SIDEBAR SEGÚN URL
// ======================================================
function activarSidebar(url) {

    document.querySelectorAll(".sidebar-link").forEach(l => l.classList.remove("active"));

    if (!url)
        return;

    document.querySelectorAll(".sidebar-link").forEach(link => {

        const destino = link.dataset.url || link.getAttribute("href");

        if (destino && url.includes(destino)) {
            link.classList.add("active");
        }
    });
}

// Navbar dinámica (Apple style)
document.addEventListener("scroll", () => {
    const nav = document.querySelector(".ic-panel-navbar");
    if (window.scrollY > 10)
        nav.classList.add("scrolled");
    else
        nav.classList.remove("scrolled");
});

// ======================================================
// TOGGLE SIDEBAR (Mostrar / Ocultar)
// ======================================================

document.addEventListener("DOMContentLoaded", () => {

    const sidebar = document.getElementById("adminSidebar");
    const toggleBtn = document.getElementById("btnToggleSidebar");
    const main = document.querySelector(".dashboard-main");

    if (!sidebar || !toggleBtn)
        return;

    toggleBtn.addEventListener("click", () => {

        // Alterna la clase "collapsed"
        sidebar.classList.toggle("collapsed");

        // Rotamos la flecha
        const icon = toggleBtn.querySelector("i");

        if (sidebar.classList.contains("collapsed")) {
            icon.classList.remove("fa-angles-left");
            icon.classList.add("fa-angles-right");
        } else {
            icon.classList.remove("fa-angles-right");
            icon.classList.add("fa-angles-left");
        }

        // Ajustamos el contenido principal
        main.classList.toggle("sidebar-collapsed");
    });
});

