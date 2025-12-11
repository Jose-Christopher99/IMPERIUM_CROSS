document.addEventListener('DOMContentLoaded', function () {
    fetch('/api/clases')
        .then(response => response.json())
        .then(clases => {
            clases.forEach(clase => {
                const containerId = 'container-' + clase.diaDeLaSemana;
                const diaContenedor = document.getElementById(containerId);
                if (diaContenedor) {
                    const claseHtml = `
                        <div class="schedule-item-public p-2 mb-2 text-center">
                            <strong>${clase.nombre}</strong><br>
                            <small>${clase.horaInicio.substring(0, 5)} - ${clase.horaFin.substring(0, 5)}</small>
                        </div>
                    `;
                    diaContenedor.innerHTML += claseHtml;
                }
            });
        })
        .catch(error => console.error('Error al cargar clases:', error));
});

document.addEventListener('DOMContentLoaded', function () {
    fetch('/api/clases')
        .then(response => response.json())
        .then(clases => {

            const dias = ['Lunes','Martes','Miércoles','Jueves','Viernes','Sábado','Domingo'];

            dias.forEach(d => {
                const cont = document.getElementById(`container-${d}`);
                if (cont) cont.innerHTML = '';
            });

            function formatearHora(hora) {
                return hora ? hora.substring(0, 5) : "";
            }

            clases.forEach(c => {

                const partes = c.fecha.split('-');
                const fechaLocal = new Date(partes[0], partes[1] - 1, partes[2]);
                const dia = fechaLocal.toLocaleDateString('es-PE', { weekday: 'long' });
                const diaCapitalizado = dia.charAt(0).toUpperCase() + dia.slice(1);

                const cont = document.getElementById(`container-${diaCapitalizado}`);
                if (!cont) return;

                const estadoBadge = c.estado
                    ? `<span class="badge bg-success">Activa</span>`
                    : `<span class="badge bg-danger">Inactiva</span>`;

                const tipo = c.tipo ? c.tipo.replace("_", " ") : "Clase";

                let coach = "—";
                if (c.coachNombre) {
                    coach = c.coachNombre + " " + (c.coachApellido ?? "");
                }

                const duracion = `${formatearHora(c.horaInicio)} - ${formatearHora(c.horaFin)}`;

                cont.innerHTML += `
                    <div class="card schedule-card mb-2">
                        <div class="card-body">
                            <div class="d-flex justify-content-between mb-1">
                                <h6 class="card-title mb-0">${c.nombre}</h6>
                                ${estadoBadge}
                            </div>
                            <p class="text-muted small mb-1">${tipo}</p>
                            <p class="card-text small mb-1">
                                <i class="bi bi-clock"></i> ${duracion}
                            </p>
                            <p class="card-text small mb-1">
                                <i class="bi bi-person"></i> Coach: ${coach}
                            </p>
                            <p class="card-text small">
                                <i class="bi bi-people"></i> Capacidad: ${c.capacidad}
                            </p>
                        </div>
                    </div>
                `;
            });

        })
        .catch(err => console.error("Error cargando clases:", err));
});

document.addEventListener("scroll", () => {
    const nav = document.querySelector(".ic-public-navbar");
    if (!nav) return;

    if (window.scrollY > 50) {
        nav.classList.add("scrolled");
    } else {
        nav.classList.remove("scrolled");
    }
});