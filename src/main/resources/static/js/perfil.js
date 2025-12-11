function showToast(message, type = "success") {
    const toast = document.getElementById("toastNotif");

    toast.textContent = message;
    toast.className = `toast-notif ${type}`;

    // Mostrar
    toast.style.opacity = "1";
    toast.style.transform = "translateY(0px)";

    // Ocultar en 3.5s
    setTimeout(() => {
        toast.style.opacity = "0";
        toast.style.transform = "translateY(20px)";
    }, 3500);
}


function initPerfil() {

    console.log("Perfil inicializado 🔥");

    const inputFoto = document.getElementById("fotoPerfil");
    let imgPreview = document.getElementById("previewFoto");
    const btnEliminarFoto = document.getElementById("eliminarFoto");
    const formPerfil = document.getElementById("perfilForm");

    if (!formPerfil) return;

    /* === Vista previa de foto === */
    inputFoto?.addEventListener("change", function (e) {
        const file = e.target.files[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = e => {
            if (imgPreview.tagName === "DIV") {
                imgPreview.outerHTML = `<img id="previewFoto" class="perfil-img" src="${e.target.result}">`;
                imgPreview = document.getElementById("previewFoto");
            } else {
                imgPreview.src = e.target.result;
            }
        };
        reader.readAsDataURL(file);
    });

    /* === Eliminar foto === */
    btnEliminarFoto?.addEventListener("click", async () => {
        if (!confirm("¿Seguro que deseas eliminar tu foto?"))
            return;

        try {
            const res = await fetch("/perfil/eliminar-foto", { method: "DELETE" });
            const data = await res.json();

            if (!data.success) {
                showToast("No se pudo eliminar la foto.", "error");
                return;
            }

            // Si vuelve a avatar → mostrar texto correctamente
            imgPreview.outerHTML = `
                <div id="previewFoto" 
                     class="perfil-avatar-text">
                    ${data.avatar[7].toUpperCase()}${data.avatar[8].toUpperCase()}
                </div>`;
            imgPreview = document.getElementById("previewFoto");

            showToast("Foto eliminada correctamente", "success");

        } catch (err) {
            showToast("Error eliminando foto", "error");
        }
    });

    /* === Cambio contraseña === */
    const passwordForm = document.getElementById("passwordForm");
    const passNueva = document.getElementById("passNueva");
    const passConfirmar = document.getElementById("passConfirmar");
    const msgPass = document.getElementById("msgPass");

    function validarPasswords() {
        if (passNueva.value !== passConfirmar.value) {
            msgPass.style.display = "block";
            return false;
        }
        msgPass.style.display = "none";
        return true;
    }

    passNueva?.addEventListener("input", validarPasswords);
    passConfirmar?.addEventListener("input", validarPasswords);

    passwordForm?.addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!validarPasswords())
            return showToast("Las contraseñas no coinciden", "error");

        const actual = passwordForm.querySelector("input[name='actual']").value;
        const nueva = passNueva.value;

        const res = await fetch("/perfil/cambiar-password", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ actual, nueva })
        });

        const data = await res.json();

        if (!data.success) {
            showToast(data.error, "error");
        } else {
            showToast("Contraseña actualizada correctamente", "success");
            passwordForm.reset();
        }
    });


    /* === Efecto Apple Music === */
    document.querySelectorAll(".perfil-card-glass").forEach(card => {
        card.addEventListener("mousemove", e => {
            const rect = card.getBoundingClientRect();
            const x = e.clientX - rect.left;
            const y = e.clientY - rect.top;
            card.style.setProperty("--mouse-x", `${x}px`);
            card.style.setProperty("--mouse-y", `${y}px`);
        });
    });
    
    document.querySelectorAll(".toggle-pass").forEach(icon => {
    icon.addEventListener("click", () => {
        const input = document.getElementById(icon.dataset.target);
        const isHidden = input.type === "password";

        input.type = isHidden ? "text" : "password";
        icon.classList.toggle("bi-eye");
        icon.classList.toggle("bi-eye-slash");
    });
});
}

document.addEventListener("DOMContentLoaded", initPerfil);
