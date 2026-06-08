/* =================================================
   Caelis Health — Dashboard charts
   ================================================= */

// Shared chart defaults — dark theme
Chart.defaults.color = '#9aa5b8';
Chart.defaults.borderColor = 'rgba(255, 255, 255, 0.06)';
Chart.defaults.font.family = "'Inter', sans-serif";

const COLORS = {
    teal:   '#06b6d4',
    blue:   '#3b82f6',
    indigo: '#6366f1',
    purple: '#a78bfa',
    pink:   '#ec4899',
    green:  '#10b981',
    orange: '#f59e0b',
    red:    '#ef4444',
};
const PALETTE = [COLORS.teal, COLORS.blue, COLORS.indigo, COLORS.purple, COLORS.pink, COLORS.green, COLORS.orange, COLORS.red];

async function fetchJson(url) {
    const r = await fetch(url);
    return r.json();
}

function gradient(ctx, from, to) {
    const g = ctx.createLinearGradient(0, 0, 0, 300);
    g.addColorStop(0, from);
    g.addColorStop(1, to);
    return g;
}

/* --- 1. Visits per day (line) --- */
(async () => {
    const data = await fetchJson('/api/analytics/visits-per-day?days=30');
    const ctx = document.getElementById('visitsPerDayChart').getContext('2d');
    new Chart(ctx, {
        type: 'line',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                label: 'Visits',
                data: data.map(d => d.value),
                borderColor: COLORS.teal,
                backgroundColor: gradient(ctx, 'rgba(6,182,212,0.35)', 'rgba(6,182,212,0)'),
                borderWidth: 2.5,
                tension: 0.35,
                pointRadius: 0,
                pointHoverRadius: 6,
                fill: true,
            }]
        },
        options: chartOpts({ ticksOnY: true })
    });
})();

/* --- 2. Status breakdown (doughnut) --- */
(async () => {
    const data = await fetchJson('/api/analytics/status-breakdown');
    new Chart(document.getElementById('statusChart'), {
        type: 'doughnut',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                data: data.map(d => d.value),
                backgroundColor: [COLORS.green, COLORS.orange, COLORS.red, COLORS.purple],
                borderColor: 'rgba(10, 20, 40, 1)',
                borderWidth: 3,
            }]
        },
        options: doughnutOpts()
    });
})();

/* --- 3. Top diagnoses (horizontal bar) --- */
(async () => {
    const data = await fetchJson('/api/analytics/top-diagnoses?limit=8');
    new Chart(document.getElementById('diagnosesChart'), {
        type: 'bar',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                data: data.map(d => d.value),
                backgroundColor: COLORS.indigo,
                borderRadius: 6,
                maxBarThickness: 22,
            }]
        },
        options: chartOpts({ indexAxis: 'y', noLegend: true })
    });
})();

/* --- 4. Visits by department (bar) --- */
(async () => {
    const data = await fetchJson('/api/analytics/visits-by-department');
    new Chart(document.getElementById('departmentsChart'), {
        type: 'bar',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                data: data.map(d => d.value),
                backgroundColor: data.map((_, i) => PALETTE[i % PALETTE.length]),
                borderRadius: 6,
                maxBarThickness: 36,
            }]
        },
        options: chartOpts({ noLegend: true })
    });
})();

/* --- 5. Top medications (horizontal bar) --- */
(async () => {
    const data = await fetchJson('/api/analytics/top-medications?limit=8');
    new Chart(document.getElementById('medsChart'), {
        type: 'bar',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                data: data.map(d => d.value),
                backgroundColor: COLORS.pink,
                borderRadius: 6,
                maxBarThickness: 22,
            }]
        },
        options: chartOpts({ indexAxis: 'y', noLegend: true })
    });
})();

/* --- 6. Patients by age (bar) --- */
(async () => {
    const data = await fetchJson('/api/analytics/patients-by-age');
    new Chart(document.getElementById('ageChart'), {
        type: 'bar',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                data: data.map(d => d.value),
                backgroundColor: COLORS.teal,
                borderRadius: 6,
                maxBarThickness: 40,
            }]
        },
        options: chartOpts({ noLegend: true })
    });
})();

/* --- 7. Patients by gender (doughnut) --- */
(async () => {
    const data = await fetchJson('/api/analytics/patients-by-gender');
    new Chart(document.getElementById('genderChart'), {
        type: 'doughnut',
        data: {
            labels: data.map(d => d.label),
            datasets: [{
                data: data.map(d => d.value),
                backgroundColor: [COLORS.purple, COLORS.blue, COLORS.orange],
                borderColor: 'rgba(10, 20, 40, 1)',
                borderWidth: 3,
            }]
        },
        options: doughnutOpts()
    });
})();

/* --- Shared options helpers --- */
function chartOpts(opts = {}) {
    return {
        responsive: true,
        maintainAspectRatio: false,
        indexAxis: opts.indexAxis || 'x',
        plugins: {
            legend: opts.noLegend ? { display: false } : { position: 'bottom', labels: { padding: 14 } },
            tooltip: {
                backgroundColor: 'rgba(15, 29, 58, 0.95)',
                titleColor: '#e6edf7',
                bodyColor: '#aeb9c7',
                padding: 12,
                borderColor: 'rgba(255,255,255,0.1)',
                borderWidth: 1,
            }
        },
        scales: {
            x: { grid: { display: false }, ticks: { font: { size: 11 } } },
            y: { grid: { color: 'rgba(255,255,255,0.04)' }, ticks: { font: { size: 11 } } }
        }
    };
}

function doughnutOpts() {
    return {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '65%',
        plugins: {
            legend: { position: 'bottom', labels: { padding: 14, boxWidth: 12 } },
            tooltip: {
                backgroundColor: 'rgba(15, 29, 58, 0.95)',
                titleColor: '#e6edf7',
                bodyColor: '#aeb9c7',
                padding: 12,
            }
        }
    };
}
