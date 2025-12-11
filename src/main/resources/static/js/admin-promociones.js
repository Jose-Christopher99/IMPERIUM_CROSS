
console.log("admin-productos-form.js cargado");

// ------------------------------
// PREVIEW DE IMAGEN
// ------------------------------
document.addEventListener("change", function (e) {

    if (e.target.id !== "imagenInput") return;

    const input = e.target;
    const img = document.getElementById("previewImagen");

    if (input.files && input.files[0]) {
        const reader = new FileReader();
        reader.onload = e => img.src = e.target.result;
        reader.readAsDataURL(input.files[0]);
    }
});


// ------------------------------
// SUBMIT AJAX (GUARDAR PRODUCTO)
// ------------------------------
document.addEventListener("submit", function (e) {

    const form = e.target;
    if (form.id !== "form-producto") return;

    e.preventDefault();

    const data = new FormData(form);

    fetch(form.action, {
        method: "POST",
        body: data,
        headers: { "X-Requested-With": "XMLHttpRequest" }
    })
        .then(r => r.text())
        .then(resp => {

            if (resp !== "OK") {
                console.error("Error guardando producto:", resp);
                alert("No se pudo guardar el producto.");
                return;
            }

            cargarContenido("/admin/productos?v=" + Date.now());
        })
        .catch(err => {
            console.error("Error AJAX guardando producto:", err);
            alert("Ocurrió un error inesperado.");
        });
});
