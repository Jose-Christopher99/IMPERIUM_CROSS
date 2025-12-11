
// LocalStorage Keys
const LS_CART_KEY = "ic_cart";
const LS_FAVS_KEY = "ic_favs";

let carrito = [];
let favoritos = new Set();

// ============================
// 🧩 Toast Imperium
// ============================
function showToast(msg) {
    const toast = document.getElementById("toastImperium");
    if (!toast) return;

    toast.textContent = msg;
    toast.classList.add("show");

    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => toast.classList.remove("show"), 2200);
}

// ============================
// 🧩 Obtener stock real desde DOM
// ============================
function obtenerStockProducto(id) {
    const col = document.querySelector(`#productosGrid [data-id="${id}"]`);
    if (!col) return 9999;
    const stock = parseInt(col.dataset.stock, 10);
    return isNaN(stock) ? 9999 : stock;
}

// ============================
// 💾 LOCALSTORAGE
// ============================
function cargarEstadoDesdeLocalStorage() {
    try {
        carrito = JSON.parse(localStorage.getItem(LS_CART_KEY)) || [];
    } catch {
        carrito = [];
    }

    try {
        favoritos = new Set(JSON.parse(localStorage.getItem(LS_FAVS_KEY))) || new Set();
    } catch {
        favoritos = new Set();
    }
}

function guardarCarrito() {
    localStorage.setItem(LS_CART_KEY, JSON.stringify(carrito));
}

function guardarFavoritos() {
    localStorage.setItem(LS_FAVS_KEY, JSON.stringify([...favoritos]));
}

// =====================================================
// 🔍 FILTROS + BUSCADOR
// =====================================================
document.addEventListener("DOMContentLoaded", () => {
    cargarEstadoDesdeLocalStorage();

    const buscador = document.getElementById("buscadorProductos");
    const filtroCategoria = document.getElementById("filtroCategoria");
    const filtroPrecio = document.getElementById("filtroPrecio");
    const grid = document.getElementById("productosGrid");

    if (!grid) return;

    const allCols = Array.from(grid.children);

    function animacionEntrada() {
        grid.querySelectorAll(".producto-card-apple").forEach((card, i) =>
            setTimeout(() => card.classList.add("card-loaded"), 40 * i)
        );
    }

    function filtrar() {
        const texto = buscador?.value.toLowerCase() || "";
        const categoriaId = filtroCategoria?.value || "";
        const precio = filtroPrecio?.value || "";
        let productos = [...allCols];

        if (texto.trim() !== "") {
            productos = productos.filter(col =>
                (col.dataset.nombre || "").toLowerCase().includes(texto) ||
                (col.dataset.categoriaNombre || "").toLowerCase().includes(texto)
            );
        }

        if (categoriaId !== "") {
            productos = productos.filter(col => col.dataset.categoriaId === categoriaId);
        }

        if (precio === "asc") {
            productos.sort((a, b) => parseFloat(a.dataset.precio) - parseFloat(b.dataset.precio));
        } else if (precio === "desc") {
            productos.sort((a, b) => parseFloat(b.dataset.precio) - parseFloat(a.dataset.precio));
        }

        grid.innerHTML = "";
        productos.forEach(col => {
            col.querySelector(".producto-card-apple")?.classList.remove("card-loaded");
            grid.appendChild(col);
        });

        animacionEntrada();
    }

    buscador?.addEventListener("input", filtrar);
    filtroCategoria?.addEventListener("change", filtrar);
    filtroPrecio?.addEventListener("change", filtrar);

    document.querySelectorAll(".fav-icon").forEach(btn => {
        if (favoritos.has(btn.dataset.id)) btn.classList.add("active");
    });

    actualizarCarritoUI();
    animacionEntrada();
    configurarEventosCheckout();
});

// =====================================================
// 🛒 AGREGAR AL CARRITO (descuento corregido)
// =====================================================
function agregarCarrito(btn) {
    const id = btn.dataset.id;
    const nombre = btn.dataset.nombre;

    const precioBase = parseFloat(btn.dataset.precio);
    const descuento = parseFloat(btn.dataset.desc || 0);

    const precio = descuento > 0
        ? precioBase - (precioBase * descuento / 100)
        : precioBase;

    let imagen = btn.dataset.img || "/img/no-image.png";
    if (!imagen.startsWith("http") && !imagen.startsWith("/uploads") && !imagen.startsWith("/img/")) {
        imagen = "/uploads/productos/" + imagen;
    }

    let stock = obtenerStockProducto(id);
    let existente = carrito.find(p => p.id === id);

    if (existente) {
        if (existente.cantidad + 1 > existente.stock) {
            showToast("No hay más stock disponible");
            return;
        }
        existente.cantidad++;
    } else {
        carrito.push({
            id,
            nombre,
            precio,
            precioOriginal: precioBase,
            descuento,
            cantidad: 1,
            imagen,
            stock
        });
    }

    actualizarCarritoUI();
    animarAddToBag();
    showToast("Producto añadido al carrito");
}

// =====================================================
// 🧮 ACTUALIZAR UI DEL CARRITO
// =====================================================
function actualizarCarritoUI() {
    const cont = document.getElementById("carritoItems");
    const totalSpan = document.getElementById("carritoTotal");
    const countSpan = document.getElementById("cartCount");

    cont.innerHTML = "";

    let total = 0;
    let unidades = 0;

    carrito.forEach((item, index) => {
        const subtotal = item.precio * item.cantidad;
        total += subtotal;
        unidades += item.cantidad;

        const precioHTML = item.descuento > 0
            ? `<span class="precio-desc">S/ ${subtotal.toFixed(2)}</span>
               <span class="precio-original">S/ ${(item.precioOriginal * item.cantidad).toFixed(2)}</span>`
            : `<span>S/ ${subtotal.toFixed(2)}</span>`;

        const row = document.createElement("div");
        row.className = "carrito-item";

        row.innerHTML = `
            <div class="carrito-img-box">
                <img src="${item.imagen}">
            </div>

            <div class="carrito-info">
                <div class="nombre">${item.nombre}</div>

                <div class="cantidad-controls">
                    <button class="cantidad-btn" onclick="restarCantidad(${index})">−</button>
                    <span class="cantidad-number">${item.cantidad}</span>
                    <button class="cantidad-btn" onclick="sumarCantidad(${index})">+</button>
                </div>
            </div>

            <div class="carrito-precio">
                ${precioHTML}
                <button onclick="eliminarItem(${index})">
                    <i class="fa fa-trash-can"></i>
                </button>
            </div>
        `;

        cont.appendChild(row);
        setTimeout(() => row.classList.add("show-item"), 40 * index);
    });

    totalSpan.textContent = total.toFixed(2);
    countSpan.textContent = unidades;

    guardarCarrito();

    const checkoutTotal = document.getElementById("checkoutTotal");
    if (checkoutTotal) checkoutTotal.textContent = total.toFixed(2);
}

// =====================================================
// ➖➕ CAMBIAR CANTIDAD
// =====================================================
function restarCantidad(i) {
    if (carrito[i].cantidad > 1) carrito[i].cantidad--;
    actualizarCarritoUI();
}

function sumarCantidad(i) {
    if (carrito[i].cantidad + 1 > carrito[i].stock) {
        showToast("No hay más stock disponible");
        return;
    }
    carrito[i].cantidad++;
    actualizarCarritoUI();
}

function eliminarItem(i) {
    carrito.splice(i, 1);
    actualizarCarritoUI();
}

// =====================================================
// 🛍️ SIDEBAR
// =====================================================
function abrirCarrito() {
    document.body.classList.add("cart-open");
    document.getElementById("sidebarCarrito")?.classList.add("open");
}

function cerrarCarrito() {
    document.body.classList.remove("cart-open");
    document.getElementById("sidebarCarrito")?.classList.remove("open");
}

// =====================================================
// ✨ Animación Add to Bag
// =====================================================
function animarAddToBag() {
    const icono = document.createElement("div");
    icono.className = "add-to-bag-animation";
    icono.innerHTML = `<i class="fa fa-bag-shopping"></i>`;
    document.body.appendChild(icono);

    void icono.offsetWidth;
    icono.classList.add("go");

    setTimeout(() => icono.remove(), 650);
}

// =====================================================
// 🧾 CHECKOUT — MÉTODOS Y CAMPOS
// =====================================================
function configurarEventosCheckout() {
    const pagoRadios = document.querySelectorAll('input[name="metodoPago"]');
    const entregaRadios = document.querySelectorAll('input[name="metodoEntrega"]');

    const pagoTarjetaFields = document.getElementById("pagoTarjetaFields");
    const pagoYapeInfo = document.getElementById("pagoYapeInfo");
    const pagoEfectivoInfo = document.getElementById("pagoEfectivoInfo");

    const entregaDeliveryFields = document.getElementById("entregaDeliveryFields");

    function actualizarPagoUI() {
        const metodo = document.querySelector('input[name="metodoPago"]:checked')?.value;

        pagoTarjetaFields?.classList.add("d-none");
        pagoYapeInfo?.classList.add("d-none");
        pagoEfectivoInfo?.classList.add("d-none");

        if (metodo === "tarjeta") pagoTarjetaFields?.classList.remove("d-none");
        if (metodo === "yape") pagoYapeInfo?.classList.remove("d-none");
        if (metodo === "efectivo") pagoEfectivoInfo?.classList.remove("d-none");
    }

    function actualizarEntregaUI() {
        const metodo = document.querySelector('input[name="metodoEntrega"]:checked')?.value;
        if (metodo === "delivery") entregaDeliveryFields?.classList.remove("d-none");
        else entregaDeliveryFields?.classList.add("d-none");
    }

    pagoRadios.forEach(r => r.addEventListener("change", actualizarPagoUI));
    entregaRadios.forEach(r => r.addEventListener("change", actualizarEntregaUI));

    actualizarPagoUI();
    actualizarEntregaUI();
}

// =====================================================
// 🧾 ABRIR Y CERRAR CHECKOUT
// =====================================================
function abrirCheckout() {
    const overlay = document.getElementById("checkoutOverlay");
    if (overlay) {
        overlay.classList.add("open");
    }
}

function cerrarCheckout() {
    const overlay = document.getElementById("checkoutOverlay");
    if (overlay) {
        overlay.classList.remove("open");
    }
}


// =====================================================
// 🎵 APPLE MUSIC — CARRUSEL INFINITO REAL
// =====================================================
(function () {
    const track = document.getElementById("appleCarouselTrack");
    if (!track) return;

    let items = Array.from(track.children);

    items.forEach(it => track.appendChild(it.cloneNode(true)));
    items.forEach(it => track.prepend(it.cloneNode(true)));

    const allItems = Array.from(track.children);
    let index = items.length;

    function getItemWidth() {
        return allItems[0].getBoundingClientRect().width + 20;
    }

    function moveCarousel(auto = false) {
        const width = getItemWidth();
        track.style.scrollBehavior = auto ? "smooth" : "auto";
        track.scrollLeft = index * width;
    }

    moveCarousel(false);

    setInterval(() => {
        index++;
        moveCarousel(true);

        if (index >= items.length * 2) {
            index = items.length;
            setTimeout(() => moveCarousel(false), 350);
        }
    }, 3500);

    let startX = 0;
    let dragging = false;

    track.addEventListener("mousedown", e => {
        dragging = true;
        startX = e.pageX;
    });

    track.addEventListener("mouseup", () => (dragging = false));

    track.addEventListener("mousemove", e => {
        if (!dragging) return;
        const dx = (startX - e.pageX) * 0.2;
        track.scrollLeft += dx;
        startX = e.pageX;
    });

    track.addEventListener("touchstart", e => {
        dragging = true;
        startX = e.touches[0].pageX;
    }, { passive: true });

    track.addEventListener("touchend", () => (dragging = false), { passive: true });

    track.addEventListener("touchmove", e => {
        if (!dragging) return;
        const dx = (startX - e.touches[0].pageX) * 0.2;
        track.scrollLeft += dx;
        startX = e.touches[0].pageX;
    }, { passive: true });

})();

// =====================================================
// 🛑 SIN STOCK — Actualización
// =====================================================
function marcarProductoSinStock(col) {
    const card = col.querySelector(".producto-card-apple");
    const btn = col.querySelector(".producto-btn-apple");
    const stockText = col.querySelector(".producto-stock-text");

    card?.classList.add("producto-sin-stock");

    if (!col.querySelector(".producto-stock-badge")) {
        const badge = document.createElement("div");
        badge.className = "producto-stock-badge";
        badge.textContent = "Sin stock";
        card.prepend(badge);
    }

    stockText.textContent = "Sin stock";
    btn.disabled = true;
    btn.textContent = "Sin stock";
}

// =====================================================
// 📦 CONFIRMAR PAGO — DESCONTAR STOCK EN UI
// =====================================================
function confirmarPago() {
    if (!carrito || carrito.length === 0) {
        showToast("Tu carrito está vacío");
        cerrarCheckout();
        return;
    }

    const metodoPago = document.querySelector('input[name="metodoPago"]:checked')?.value;
    const metodoEntrega = document.querySelector('input[name="metodoEntrega"]:checked')?.value;

    if (!metodoPago || !metodoEntrega) {
        showToast("Selecciona método de pago y entrega");
        return;
    }

    const total = parseFloat(document.getElementById("carritoTotal").textContent) || 0;

    const payload = {
        total,
        metodoPago,
        metodoEntrega,
        direccion: metodoEntrega === "delivery" ? document.getElementById("direccionDelivery")?.value.trim() : null,
        referencia: metodoEntrega === "delivery" ? document.getElementById("referenciaDelivery")?.value.trim() : null,
        items: carrito.map(it => ({
            idProducto: parseInt(it.id),
            cantidad: it.cantidad,
            precioUnitario: it.precio
        }))
    };

    fetch("/api/ventas/crear", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "include",
        body: JSON.stringify(payload)
    })
        .then(r => {
            if (r.redirected && r.url.includes("/login")) {
                window.location.href = r.url;
                throw new Error("REDIRECT_LOGIN");
            }
            return r.text();
        })
        .then(resp => {
            if (resp.startsWith("OK")) {
                
                carrito.forEach(item => {
                    const col = document.querySelector(`#productosGrid [data-id="${item.id}"]`);
                    if (!col) return;

                    let nuevoStock = (parseInt(col.dataset.stock, 10) || 0) - item.cantidad;
                    col.dataset.stock = nuevoStock;

                    if (nuevoStock > 0) {
                        col.querySelector(".producto-stock-text").textContent = "Stock: " + nuevoStock;
                    } else {
                        marcarProductoSinStock(col);
                    }
                });

                carrito = [];
                guardarCarrito();
                actualizarCarritoUI();
                cerrarCheckout();
                cerrarCarrito();
                showToast("Pedido registrado correctamente ✨");

            } else showToast("No se pudo registrar el pedido");
        })
        .catch(() => showToast("Error de conexión al registrar el pedido"));
}
