// charts.js — Chart.js rendering helpers

let chartInstances = {};

function destroyChart(id) {
  if (chartInstances[id]) {
    chartInstances[id].destroy();
    delete chartInstances[id];
  }
}

function renderTrendChart(monthlyData) {
  destroyChart('trendChart');
  const ctx = document.getElementById('trendChart');
  if (!ctx || !monthlyData?.length) return;
  const labels = monthlyData.map(m => formatMonth(m.month));
  chartInstances['trendChart'] = new Chart(ctx, {
    type: 'line',
    data: {
      labels,
      datasets: [
        {
          label: 'Income',
          data: monthlyData.map(m => Number(m.income)),
          borderColor: '#1D9E75', backgroundColor: '#1D9E7518',
          tension: 0.4, fill: true, pointRadius: 4, pointHoverRadius: 6
        },
        {
          label: 'Expenses',
          data: monthlyData.map(m => Number(m.expense)),
          borderColor: '#D85A30', backgroundColor: '#D85A3018',
          tension: 0.4, fill: true, pointRadius: 4, pointHoverRadius: 6
        }
      ]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        y: { ticks: { callback: v => '₹' + formatK(v), font: { size: 11 } }, grid: { color: 'rgba(0,0,0,.05)' } },
        x: { ticks: { font: { size: 11 } }, grid: { display: false } }
      }
    }
  });
}

function renderDonutChart(catData, catMeta) {
  destroyChart('donutChart');
  const ctx = document.getElementById('donutChart');
  if (!ctx) return;
  const entries = Object.entries(catData || {}).sort((a, b) => Number(b[1]) - Number(a[1])).slice(0, 7);
  if (!entries.length) return;
  const labels = entries.map(([k]) => k);
  const values = entries.map(([, v]) => Number(v));
  const colors = labels.map(l => catMeta[l]?.color || '#888');

  chartInstances['donutChart'] = new Chart(ctx, {
    type: 'doughnut',
    data: {
      labels,
      datasets: [{ data: values, backgroundColor: colors, borderWidth: 2, borderColor: '#fff' }]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      cutout: '65%'
    }
  });

  // Legend
  const total = values.reduce((s, v) => s + v, 0);
  const legend = document.getElementById('donutLegend');
  if (legend) {
    legend.innerHTML = entries.map(([cat, val], i) => `
      <div class="legend-row">
        <span class="legend-dot" style="background:${colors[i]}"></span>
        <span class="legend-label">${catMeta[cat]?.icon || ''} ${cat}</span>
        <span class="legend-val">${Math.round(Number(val) / total * 100)}%</span>
      </div>`).join('');
  }
}

function renderBarChart(monthlyData) {
  destroyChart('barChart');
  const ctx = document.getElementById('barChart');
  if (!ctx || !monthlyData?.length) return;
  const labels = monthlyData.map(m => formatMonth(m.month));
  chartInstances['barChart'] = new Chart(ctx, {
    type: 'bar',
    data: {
      labels,
      datasets: [
        { label: 'Income', data: monthlyData.map(m => Number(m.income)), backgroundColor: '#1D9E7560', borderColor: '#1D9E75', borderWidth: 1, borderRadius: 4 },
        { label: 'Expenses', data: monthlyData.map(m => Number(m.expense)), backgroundColor: '#D85A3060', borderColor: '#D85A30', borderWidth: 1, borderRadius: 4 }
      ]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        y: { ticks: { callback: v => '₹' + formatK(v), font: { size: 11 } }, grid: { color: 'rgba(0,0,0,.05)' } },
        x: { ticks: { font: { size: 11 }, autoSkip: false, maxRotation: 30 }, grid: { display: false } }
      }
    }
  });
}

function renderSavingsChart(monthlyData) {
  destroyChart('savingsChart');
  const ctx = document.getElementById('savingsChart');
  if (!ctx || !monthlyData?.length) return;
  const labels = monthlyData.map(m => formatMonth(m.month));
  chartInstances['savingsChart'] = new Chart(ctx, {
    type: 'line',
    data: {
      labels,
      datasets: [{
        label: 'Savings Rate %',
        data: monthlyData.map(m => Number(m.savingsRate).toFixed(1)),
        borderColor: '#378ADD', backgroundColor: '#378ADD18',
        tension: 0.4, fill: true, pointRadius: 4
      }]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        y: { ticks: { callback: v => v + '%', font: { size: 11 } }, grid: { color: 'rgba(0,0,0,.05)' } },
        x: { ticks: { font: { size: 11 }, autoSkip: false, maxRotation: 30 }, grid: { display: false } }
      }
    }
  });
}

// ── Helpers ──────────────────────────────────────────────────
function formatK(n) {
  if (Math.abs(n) >= 100000) return (n / 100000).toFixed(1) + 'L';
  if (Math.abs(n) >= 1000) return (n / 1000).toFixed(1) + 'k';
  return Math.round(n);
}

function formatMonth(str) {
  if (!str) return '';
  const d = new Date(str + '-01');
  return d.toLocaleDateString('en-IN', { month: 'short', year: '2-digit' });
}
