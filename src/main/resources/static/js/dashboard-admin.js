console.log("Dashboard admin cargado");

window.chartMembresiasInstance = null;
window.chartIngresosInstance = null;

async function cargarDashboard() {

    try {
        let params = [];
        const mes = filtroMes.value;
        const anio = filtroAnio.value;
        const categoria = filtroCategoria.value;

        if (mes) params.push("mes=" + mes);
        if (anio) params.push("anio=" + anio);
        if (categoria) params.push("categoria=" + categoria);

        let url = "/admin/api/dashboard";
        if (params.length) url += "?" + params.join("&");

        const res = await fetch(url);
        const data = await res.json();

        // KPIs
        m_totalUsuarios.textContent = data.totalUsuarios;
        m_activas.textContent = data.activas;
        m_pausadas.textContent = data.pausadas;
        m_vencidas.textContent = data.vencidas;
        m_reservasHoy.textContent = data.reservasHoy;
        m_ingresosMes.textContent = "S/ " + data.ingresosMes.toFixed(2);

        // DONUT CHART
        const donut = document.getElementById("chartMembresias");
        if (donut) {
            if (chartMembresiasInstance) chartMembresiasInstance.destroy();

            chartMembresiasInstance = new Chart(donut, {
                type: "doughnut",
                data: {
                    labels: ["Activas", "Pausadas", "Vencidas"],
                    datasets: [{
                        data: [data.activas, data.pausadas, data.vencidas],
                        backgroundColor: ["#22c55e", "#facc15", "#ef4444"],
                        hoverOffset: 12
                    }]
                },
                options: {
                    plugins: {
                        legend: { labels: { color: "white" } }
                    }
                }
            });
        }

        // LINE CHART
        const ctx = chartIngresos.getContext("2d");
        if (ctx) {
            if (chartIngresosInstance) chartIngresosInstance.destroy();

            const gradient = ctx.createLinearGradient(0, 0, 0, 300);
            gradient.addColorStop(0, "rgba(59,130,246,0.45)");
            gradient.addColorStop(1, "rgba(59,130,246,0)");

            chartIngresosInstance = new Chart(ctx, {
                type: "line",
                data: {
                    labels: data.chartMeses,
                    datasets: [{
                        label: "Ingresos (S/)",
                        data: data.chartIngresos,
                        borderColor: "#3b82f6",
                        borderWidth: 3,
                        fill: true,
                        backgroundColor: gradient,
                        tension: 0.45,
                        pointRadius: 4
                    }]
                },
                options: {
                    scales: {
                        x: { ticks: { color: "white" } },
                        y: { ticks: { color: "white" } }
                    }
                }
            });
        }

    } catch (e) {
        console.error("Error dashboard:", e);
    }

}

btnAplicarFiltros.addEventListener("click", cargarDashboard);
setTimeout(cargarDashboard, 300);
