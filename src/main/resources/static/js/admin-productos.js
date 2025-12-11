
console.log("JS Productos cargado");

// ELIMINAR PRODUCTO
document.addEventListener("click", function (e) {
    const btn = e.target.closest(".btn-eliminar-producto");
    if (!btn) return;

    const id = btn.dataset.id;

    if (!confirm("¿Seguro que deseas eliminar este producto?")) return;

    fetch("/admin/productos/eliminar/" + id, {
        method: "POST",
        headers: { "X-Requested-With": "XMLHttpRequest" }
    })
        .then(r => r.text())
        .then(resp => {
            if (resp === "OK") {
                alert("Producto eliminado correctamente.");
                cargarContenido("/admin/productos");
            } else {
                alert("No se pudo eliminar el producto.");
            }
        });
});
