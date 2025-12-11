
(function () {

    // Evitar doble carga del script
    if (window.__ADMIN_PEDIDOS_BOUND) return;
    window.__ADMIN_PEDIDOS_BOUND = true;

    // -----------------------------------------------------
    // LIMPIA BACKDROPS Y RESTAURA OVERLAY
    // -----------------------------------------------------
function limpiarBackdrops() {
    document.querySelectorAll(".modal-backdrop").forEach(b => b.remove());
    document.body.classList.remove("modal-open");
    document.body.style.overflow = "";

    // 🔥 Asegurar que el overlay vuelva a su estado normal
    const overlay = document.querySelector(".dashboard-overlay");
    if (overlay) overlay.classList.remove("hide-overlay");
}


    // -----------------------------------------------------
    // OBTENER / CREAR INSTANCIA DEL MODAL
    // -----------------------------------------------------
    function getModalInstance() {
        const modalEl = document.getElementById("pedidoModal");
        if (!modalEl) return null;

        if (!window.__modalPedido || window.__modalPedido._element !== modalEl) {
            window.__modalPedido = new bootstrap.Modal(modalEl, {
                backdrop: true,
                keyboard: true
            });
        }
        return window.__modalPedido;
    }

    // -----------------------------------------------------
    // CARGAR UNA PÁGINA DE PEDIDOS DENTRO DEL PANEL
    // -----------------------------------------------------
    async function irAPagina(nuevaPagina) {
        const paginationBox = document.querySelector(".ic-pagination-box");
        if (!paginationBox) return;

        const totalPages = parseInt(paginationBox.dataset.totalPages || "1", 10);
        if (nuevaPagina < 0) nuevaPagina = 0;
        if (nuevaPagina >= totalPages) nuevaPagina = totalPages - 1;

        try {
            const resp = await fetch(`/admin/pedidos?page=${nuevaPagina}&size=10`, {
                headers: { "X-Requested-With": "XMLHttpRequest" }
            });

            const html = await resp.text();

            const cont = document.getElementById("contenido-dinamico");
            if (!cont) return;

            cont.innerHTML = html;

        } catch (err) {
            console.error("Error cargando página de pedidos:", err);
        }
    }

    // -----------------------------------------------------
    // CLICK GLOBAL (DELEGADO)
    // -----------------------------------------------------
    document.addEventListener("click", async (e) => {

        // ---------------------------------------------
        // 1) VER DETALLE (icono de ojo)
        // ---------------------------------------------
        const btnVer = e.target.closest(".ver-pedido-btn");
        if (btnVer) {

            const id = btnVer.dataset.id;
            if (!id) return;

            const modal = getModalInstance();
            const bodyEl = document.getElementById("modal-pedido-body");
            if (!modal || !bodyEl) return;

            try {
                const resp = await fetch(`/admin/pedidos/${id}/detalle?v=${Date.now()}`, {
                    headers: { "X-Requested-With": "XMLHttpRequest" }
                });

                if (!resp.ok) {
                    bodyEl.innerHTML = `<p class="text-danger">No se pudo cargar el pedido.</p>`;
                    limpiarBackdrops();
                    modal.show();
                    return;
                }

                const html = await resp.text();
                bodyEl.innerHTML = html;

                limpiarBackdrops();

                // 🔥 OCULTA overlay del panel para que NO tape el modal
                document.querySelector(".dashboard-overlay")?.classList.add("hide-overlay");

                modal.show();

            } catch (err) {
                console.error("Error cargando pedido:", err);
                bodyEl.innerHTML = `<p class="text-danger">Error al cargar el pedido.</p>`;
                limpiarBackdrops();

                // También ocultar overlay aquí
                document.querySelector(".dashboard-overlay")?.classList.add("hide-overlay");

                modal.show();
            }

            return;
        }

        // ---------------------------------------------
        // 2) CAMBIAR ESTADO
        // ---------------------------------------------
        const btnEstado = e.target.closest(".estado-btn");
        if (btnEstado) {

            const estado = btnEstado.dataset.estado;
            const btnNota = document.getElementById("btnGuardarNota");
            if (!btnNota) return;

            const idPedido = btnNota.dataset.id;
            if (!idPedido) return;

            try {
                const resp = await fetch(`/admin/pedidos/${idPedido}/estado`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded",
                        "X-Requested-With": "XMLHttpRequest"
                    },
                    body: "estado=" + encodeURIComponent(estado)
                });

                if (!resp.ok) {
                    alert("No se pudo actualizar el estado.");
                    return;
                }

                document.querySelectorAll(".estado-btn")
                    .forEach(b => b.classList.remove("active"));

                btnEstado.classList.add("active");

            } catch (err) {
                console.error(err);
                alert("Error al actualizar estado.");
            }

            return;
        }

        // ---------------------------------------------
        // 3) GUARDAR NOTA INTERNA
        // ---------------------------------------------
        const btnGuardarNota = e.target.closest("#btnGuardarNota");
        if (btnGuardarNota) {

            const idPedido = btnGuardarNota.dataset.id;
            const notaEl = document.getElementById("notaPedido");

            try {
                await fetch(`/admin/pedidos/${idPedido}/nota`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded",
                        "X-Requested-With": "XMLHttpRequest"
                    },
                    body: "nota=" + encodeURIComponent(notaEl.value)
                });

                alert("Nota guardada correctamente.");

            } catch (err) {
                console.error(err);
                alert("Error guardando nota.");
            }

            return;
        }

        // ---------------------------------------------
        // 4) EXPORTAR PDF
        // ---------------------------------------------
        const btnPdf = e.target.closest("#btnExportPdf");
        if (btnPdf) {
            const idPedido = btnPdf.dataset.id;
            window.open(`/admin/pedidos/${idPedido}/pdf`, "_blank");
            return;
        }

        // ---------------------------------------------
        // 5) PAGINACIÓN PREV / NEXT
        // ---------------------------------------------
        const btnPrev = e.target.closest("#prevPage");
        if (btnPrev) {
            const box = document.querySelector(".ic-pagination-box");
            const current = parseInt(box.dataset.currentPage || "0", 10);
            irAPagina(current - 1);
            return;
        }

        const btnNext = e.target.closest("#nextPage");
        if (btnNext) {
            const box = document.querySelector(".ic-pagination-box");
            const current = parseInt(box.dataset.currentPage || "0", 10);
            irAPagina(current + 1);
            return;
        }

    }); // END CLICK GLOBAL

    // -----------------------------------------------------
    // ENTER PARA INPUT DE PAGINACIÓN
    // -----------------------------------------------------
    document.addEventListener("keydown", (e) => {
        if (e.target && e.target.id === "pageNumber" && e.key === "Enter") {
            const val = parseInt(e.target.value, 10);
            if (isNaN(val)) return;
            irAPagina(val - 1);
        }
    });

})(); // FIN IIFE
