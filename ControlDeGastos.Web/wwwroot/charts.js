let charts = {};

function crearGraficoTorta(canvasId, labels, valores, colores) {
    if (charts[canvasId]) {
        charts[canvasId].destroy();
        delete charts[canvasId];
    }
    const ctx = document.getElementById(canvasId);
    if (!ctx) return;
    void ctx.parentElement?.offsetHeight;
    charts[canvasId] = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: colores,
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: {
                        font: { size: 12 },
                        boxWidth: 12,
                        padding: 14,
                        generateLabels: function(chart) {
                            const data = chart.data;
                            const total = data.datasets[0].data.reduce((a, b) => a + b, 0);
                            return data.labels.map((label, i) => {
                                const valor = data.datasets[0].data[i];
                                const pct = total > 0 ? (valor / total * 100).toFixed(1) : 0;
                                return {
                                    text: `${label}  $${valor.toLocaleString('es-AR', { maximumFractionDigits: 0 })}  (${pct}%)`,
                                    fillStyle: data.datasets[0].backgroundColor[i],
                                    strokeStyle: '#fff',
                                    lineWidth: 2,
                                    index: i,
                                    hidden: !chart.getDataVisibility(i)
                                };
                            });
                        }
                    }
                },
                tooltip: {
                    callbacks: {
                        label: ctx => ` $${ctx.parsed.toLocaleString('es-AR', { maximumFractionDigits: 0 })}`
                    }
                }
            }
        }
    });
}

function crearGraficoBarras(canvasId, labels, valores) {
    if (charts[canvasId]) {
        charts[canvasId].destroy();
        delete charts[canvasId];
    }
    const ctx = document.getElementById(canvasId);
    if (!ctx) return;
    void ctx.parentElement?.offsetHeight;
    charts[canvasId] = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Total ($)',
                data: valores,
                backgroundColor: '#6c63ff99',
                borderColor: '#6c63ff',
                borderWidth: 2,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: ctx => ` $${ctx.parsed.y.toLocaleString('es-AR', { maximumFractionDigits: 0 })}`
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: val => '$' + val.toLocaleString('es-AR')
                    },
                    grid: { color: '#f0f0f0' }
                },
                x: { grid: { display: false } }
            }
        }
    });
}
