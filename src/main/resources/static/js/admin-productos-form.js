// ======================================================
// FORMULARIO PRODUCTOS – AJAX FIJO
// ======================================================

console.log("admin-productos-form.js cargado correctamente");

(function initFormProductos(){

    const form = document.querySelector("#form-producto");
    if (!form) {
        console.log("❌ No se encontró #form-producto");
        return;
    }

    const inputFile = document.querySelector("#imagenInput");
    const preview = document.querySelector("#previewImagen");

    console.log("Form de productos detectado.");

    // ============================
    // PREVIEW DE IMAGEN
    // ============================
    if (inputFile) {
        inputFile.addEventListener("change", () => {
            const file = inputFile.files[0];
            if (file) preview.src = URL.createObjectURL(file);
        });
    }

    // ============================
    // SUBMIT AJAX UNIFICADO
    // ============================
    form.addEventListener("submit", (e) => {
        e.preventDefault(); // 🔥 evita POST normal SIEMPRE

        const data = new FormData(form);

        const file = inputFile?.files[0];
        if (file) {
            data.set("imagen", file);  // nombre correcto
        }

        fetch(form.action, {
            method: "POST",
            body: data
        })
        .then(r => r.text())
        .then(resp => {
            if (resp === "OK") {
                console.log("Producto guardado correctamente.");
                cargarContenido("/admin/productos");
            } else {
                alert("Ocurrió un error inesperado al guardar.");
                console.log("Respuesta del servidor:", resp);
            }
        })
        .catch(err => console.error("Error AJAX guardando producto:", err));
    });

})();
