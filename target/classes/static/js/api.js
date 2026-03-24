// api.js — all backend communication

const BASE = '/api';

async function apiFetch(path, options = {}) {
  try {
    const res = await fetch(BASE + path, {
      headers: { 'Content-Type': 'application/json', ...options.headers },
      ...options
    });
    const json = await res.json();
    if (!json.success && res.status >= 400) throw new Error(json.message || 'Request failed');
    return json;
  } catch (e) {
    showToast(e.message, 'error');
    throw e;
  }
}

// ── Transactions ────────────────────────────────────────────
const API = {
  transactions: {
    getAll: (params = {}) => {
      const q = new URLSearchParams(Object.fromEntries(Object.entries(params).filter(([, v]) => v)));
      return apiFetch('/transactions?' + q);
    },
    getById: id => apiFetch(`/transactions/${id}`),
    create: data => apiFetch('/transactions', { method: 'POST', body: JSON.stringify(data) }),
    update: (id, data) => apiFetch(`/transactions/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: id => apiFetch(`/transactions/${id}`, { method: 'DELETE' }),
    getSummary: (startDate, endDate) => {
      const q = new URLSearchParams(Object.fromEntries(Object.entries({ startDate, endDate }).filter(([, v]) => v)));
      return apiFetch('/transactions/summary?' + q);
    },
    getReport: () => apiFetch('/transactions/report'),
    getRecent: (limit = 5) => apiFetch(`/transactions/recent?limit=${limit}`),
    getCategoryExpenses: (startDate, endDate) => {
      const q = new URLSearchParams(Object.fromEntries(Object.entries({ startDate, endDate }).filter(([, v]) => v)));
      return apiFetch('/transactions/category-expenses?' + q);
    }
  },
  budgets: {
    getAll: (month) => apiFetch(`/budgets${month ? '?month=' + month : ''}`),
    save: data => apiFetch('/budgets', { method: 'POST', body: JSON.stringify(data) }),
    delete: id => apiFetch(`/budgets/${id}`, { method: 'DELETE' })
  },
  recurring: {
    getAll: () => apiFetch('/recurring'),
    create: data => apiFetch('/recurring', { method: 'POST', body: JSON.stringify(data) }),
    apply: id => apiFetch(`/recurring/${id}/apply`, { method: 'POST' }),
    delete: id => apiFetch(`/recurring/${id}`, { method: 'DELETE' })
  },
  categories: {
    getAll: () => apiFetch('/categories'),
    create: data => apiFetch('/categories', { method: 'POST', body: JSON.stringify(data) }),
    update: (id, data) => apiFetch(`/categories/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: id => apiFetch(`/categories/${id}`, { method: 'DELETE' })
  }
};

function exportData(type) {
  window.open(`/api/export/${type}`, '_blank');
}
