
console.log("admin-clases.js cargado correctamente");

// =========================================================
// FUNCIÓN PRINCIPAL DE INICIALIZACIÓN
// =========================================================
window.initAdminClases = function () {

    activarFiltroClases();
    activarBuscadorClases();
    activarSwitchVista();
    activarBotonesAccion();
};


// =========================================================
// 1) FILTRO POR TIPO (WOD / OPENBOX / EVENTO / TODOS)
// =========================================================
function activarFiltroClases() {

    const chips = document.querySelectorAll(".ic-filter-chip");
    const filas = document.querySelectorAll(".clase-row");

    chips.forEach(chip => {
        chip.addEventListener("click", () => {

            chips.forEach(c => c.classList.remove("active"));
            chip.classList.add("active");

            const tipo = chip.dataset.filter;

            filas.forEach(fila => {

                const filaTipo = fila.getAttribute("data-tipo");

                if (tipo === "ALL" || filaTipo === tipo) {
                    fila.style.display = "";
                } else {
                    fila.style.display = "none";
                }
            });
        });
    });
}


// =========================================================
// 2) BUSCADOR (por nombre, coach, tipo..)
// =========================================================
function activarBuscadorClases() {

    const input = document.getElementById("ic-search-input");
    if (!input) return;

    input.addEventListener("input", () => {

        const texto = input.value.toLowerCase();
        const filas = document.querySelectorAll(".clase-row");

        filas.forEach(fila => {

            const contenido = fila.innerText.toLowerCase();

            fila.style.display = contenido.includes(texto) ? "" : "none";
        });
    });
}


// =========================================================
// 3) SWITCH DE VISTA (Tabla / Agenda / Calendario)
// =========================================================
function activarSwitchVista() {

    const botones = document.querySelectorAll(".ic-view-btn");

    botones.forEach(btn => {

        btn.addEventListener("click", () => {

            if (btn.hasAttribute("disabled")) return;

            // activar botón
            botones.forEach(b => b.classList.remove("active"));
            btn.classList.add("active");

            // cambiar vista
            const vista = btn.dataset.view;

            document.querySelectorAll(".clases-view").forEach(v => v.classList.add("d-none"));
            document.getElementById("view-" + vista)?.classList.remove("d-none");
        });
    });
}


// =========================================================
// 4) BOTONES DE ACCIÓN (editar y eliminar)
// =========================================================
function activarBotonesAccion() {

    // EDITAR
    document.querySelectorAll(".btn-editar-clase").forEach(boton => {
        boton.addEventListener("click", () => {
            const url = boton.dataset.url;
            cargarContenido(url);
        });
    });

    // ELIMINAR
    document.querySelectorAll(".btn-eliminar-clase").forEach(boton => {
        boton.addEventListener("click", () => {

            if (!confirm("¿Eliminar esta clase?")) return;

            fetch(boton.dataset.url, {
                method: "POST",
                headers: { "X-Requested-With": "XMLHttpRequest" }
            })
            .then(r => r.text())
            .then(resp => {
                if (resp === "OK") {
                    mostrarMensaje("Clase eliminada correctamente");
                    cargarContenido("/admin/clases/view");
                } else {
                    mostrarMensaje("No se pudo eliminar la clase", "danger");
                }
            });
        });
    });
}
