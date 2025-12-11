
document.addEventListener("DOMContentLoaded", () => {

    // Obtener todos los selects estilizados
    const selects = document.querySelectorAll(".cm-select");

    selects.forEach(select => {
        const wrapper = select.closest(".cm-select-wrapper");
        const icon = wrapper?.querySelector(".cm-select-icon");

        if (!wrapper || !icon) return;

        // 🎯 Agregar clase activa cuando se abre
        select.addEventListener("focus", () => {
            wrapper.classList.add("cm-select-active");
            icon.classList.add("rotate");
        });

        // 🎯 Remover clase activa al cerrar
        select.addEventListener("blur", () => {
            wrapper.classList.remove("cm-select-active");
            icon.classList.remove("rotate");
        });

        // ✨ Cambiar color del wrapper cuando se elige una opción
        select.addEventListener("change", () => {
            wrapper.classList.add("cm-selected");

            // Pequeño feedback visual (micro-animación)
            wrapper.animate(
                [
                    { transform: "scale(1)" },
                    { transform: "scale(1.015)" },
                    { transform: "scale(1)" }
                ],
                { duration: 160, easing: "ease-out" }
            );
        });
    });

});
