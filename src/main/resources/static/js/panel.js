
window.showToast = function (message, type = "success") {

    let toast = document.getElementById("toastNotif");

    if (!toast) {
        toast = document.createElement("div");
        toast.id = "toastNotif";
        toast.className = "toast-notif";
        document.body.appendChild(toast);
    }

    toast.textContent = message;
    toast.classList.remove("success", "error", "info");
    toast.classList.add(type);

    toast.style.opacity = "1";
    toast.style.transform = "translateY(0)";

    setTimeout(() => {
        toast.style.opacity = "0";
        toast.style.transform = "translateY(20px)";
    }, 3500);
};

document.addEventListener("DOMContentLoaded", () => {

    const content = document.getElementById("dashboard-content");

    /* =========================================================
       🧹 LIMPIAR EVENTOS ANTES DE CADA CARGA AJAX
    ========================================================= */
    function resetGlobalEvents() {
        window.__RESERVAS_EVENT_BOUND = false;
        window.__BTN_CONFIRM_EVENT_BOUND = false;
    }

    /* =========================================================
       📌 Cargar usuario-horarios.js solo una vez
    ========================================================= */
    function ensureUsuarioHorarios(callback) {
        if (window.__USR_HORARIOS_JS) {
            callback && callback();
            return;
        }

        const s = document.createElement("script");
        s.src = "/js/usuario-horarios.js";
        s.onload = () => {
            window.__USR_HORARIOS_JS = true;
            callback && callback();
        };
        document.body.appendChild(s);
    }

    /* =========================================================
       📌 Cargar mis-reservas.js solo una vez
    ========================================================= */
    function ensureMisReservas(callback) {

        if (!window.__MIS_RESERVAS_CSS) {
            const css = document.createElement("link");
            css.rel = "stylesheet";
            css.href = "/css/mis-reservas.css";
            document.head.appendChild(css);
            window.__MIS_RESERVAS_CSS = true;
        }

        if (window.__MIS_RESERVAS_JS) {
            callback && callback();
            return;
        }

        const s = document.createElement("script");
        s.src = "/js/mis-reservas.js";
        s.onload = () => {
            window.__MIS_RESERVAS_JS = true;
            callback && callback();
        };
        document.body.appendChild(s);
    }


    /* =========================================================
       🔄 CARGA AJAX
    ========================================================= */
    async function cargarPagina(url) {

        try {
            // limpiar eventos antes de cargar nueva vista
            resetGlobalEvents();

            const response = await fetch(url, {
                headers: { "X-Requested-With": "XMLHttpRequest" }
            });

            const html = await response.text();
            content.innerHTML = html;

            // Ejecutar scripts internos SIN recargar externos
            const scripts = content.querySelectorAll("script");
            scripts.forEach(oldScript => {

                if (oldScript.src) return; // no ejecutamos scripts externos

                const newScript = document.createElement("script");
                newScript.textContent = oldScript.textContent;
                document.body.appendChild(newScript);
                newScript.remove();
            });

            /* ============================
               ⭐ HORARIOS
            ============================ */
            if (url.includes("/horarios")) {

                ensureUsuarioHorarios(() => {

                    window.btnConfirmarReserva = document.getElementById("btn-confirmar-reserva");

                    setTimeout(() => {
                        if (typeof cargarHorarios === "function") {
                            cargarHorarios();
                        }
                    }, 80);
                });
            }

            /* ============================
               ⭐ MIS RESERVAS
            ============================ */
            if (url.includes("/mis-reservas")) {

                ensureMisReservas(() => {

                    setTimeout(() => {
                        if (typeof cargarMisReservas === "function") {
                            cargarMisReservas();
                        }
                    }, 80);

                });
            }

            /* ============================
               ⭐ PERFIL
            ============================ */
            if (url.includes("/perfil")) {

                const s = document.createElement("script");
                s.src = "/js/perfil.js";
                s.onload = () => {
                    if (typeof initPerfil === "function") initPerfil();
                };
                document.body.appendChild(s);
            }

        } catch (err) {
            console.error("❌ Error cargando sección:", err);
            content.innerHTML = `
                <div class="alert alert-danger mt-4 text-center">
                    ❌ No se pudo cargar la sección.
                </div>`;
        }
    }



    /* =========================================================
       📌 CLICK EN OPCIONES DEL SIDEBAR
    ========================================================= */
    document.querySelectorAll("[data-page]").forEach(el => {
        el.addEventListener("click", (e) => {
            e.preventDefault();

            document.querySelectorAll(".sidebar-link").forEach(l =>
                l.classList.remove("active")
            );

            if (el.classList.contains("sidebar-link"))
                el.classList.add("active");

            cargarPagina(el.dataset.page);
        });
    });

    /* =========================================================
       📌 Logo
    ========================================================= */
    document.querySelector(".ic-navbar-logo")?.addEventListener("click", () => {
        window.location.href = "/panel";
    });

    /* =========================================================
       🎛 SIDEBAR
    ========================================================= */
   document.getElementById("toggleSidebar")?.addEventListener("click", () => {
    const sidebar = document.querySelector(".dashboard-sidebar");
    const icon = document.querySelector("#toggleSidebar i");

    // Activar clase correcta
    sidebar.classList.toggle("collapsed");

    // Cambiar dirección del ícono
    icon.classList.toggle("bi-chevron-right");
    icon.classList.toggle("bi-chevron-left");
});


});
