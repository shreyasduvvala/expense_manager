// app.js — main application logic

// ── State ────────────────────────────────────────────────────
let state = {
  categories: [],
  currentPage: 0,
  perPage: 10,
  sortField: 'date',
  sortDir: 'desc',
  totalTx: 0,
  selectedMonth: ''
};

// ── Init ─────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', async () => {
  const today = new Date().toISOString().split('T')[0];
  document.getElementById('fDate').value = today;
  document.getElementById('rNextDate').value = today;

  await loadCategories();
  populateMonthFilter();
  loadDashboard();
  pingServer();
  setInterval(pingServer, 30000);
});

async function pingServer() {
  try {
    await fetch('/api/categories');
    document.getElementById('serverStatus').className = 'status-dot green';
    document.getElementById('serverStatusText').textContent = 'Connected';
  } catch {
    document.getElementById('serverStatus').className = 'status-dot red';
    document.getElementById('serverStatusText').textContent = 'Disconnected';
  }
}

// ── Navigation ───────────────────────────────────────────────
function showPage(name, el) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
  const page = document.getElementById('page-' + name);
  if (page) page.classList.add('active');
  if (el) el.classList.add('active');
  else {
    const navBtn = document.querySelector(`.nav-item[data-page="${name}"]`);
    if (navBtn) navBtn.classList.add('active');
  }
  const titles = { dashboard: 'Dashboard', transactions: 'Transactions', add: 'Add Transaction', budgets: 'Budgets', recurring: 'Recurring', reports: 'Reports', categories: 'Categories' };
  document.getElementById('pageTitle').textContent = titles[name] || '';

  if (name === 'dashboard') loadDashboard();
  if (name === 'transactions') { state.currentPage = 0; loadTransactions(); }
  if (name === 'budgets') loadBudgets();
  if (name === 'recurring') loadRecurring();
  if (name === 'reports') loadReports();
  if (name === 'categories') loadCategoriesPage();
  if (name === 'add') {
    if (!state.editId) resetForm();
    document.getElementById('formHeading').textContent = state.editId ? 'Edit Transaction' : 'Add Transaction';
    document.getElementById('deleteBtn').style.display = state.editId ? 'inline-flex' : 'none';
  }
}

function toggleSidebar() {
  document.getElementById('sidebar').classList.toggle('open');
}

function onMonthChange() {
  state.selectedMonth = document.getElementById('globalMonthFilter').value;
  const activePage = document.querySelector('.page.active')?.id?.replace('page-', '');
  if (activePage) showPage(activePage);
}

// ── Month filter ─────────────────────────────────────────────
function populateMonthFilter() {
  const sel = document.getElementById('globalMonthFilter');
  const now = new Date();
  sel.innerHTML = '<option value="">All time</option>';
  for (let i = 0; i < 12; i++) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1);
    const val = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
    const label = d.toLocaleDateString('en-IN', { month: 'long', year: 'numeric' });
    const opt = document.createElement('option');
    opt.value = val; opt.textContent = label;
    if (i === 0) opt.selected = true;
    sel.appendChild(opt);
  }
  state.selectedMonth = sel.value;
}

function getMonthRange(monthStr) {
  if (!monthStr) return { startDate: undefined, endDate: undefined };
  const [y, m] = monthStr.split('-').map(Number);
  const start = new Date(y, m - 1, 1);
  const end = new Date(y, m, 0);
  return {
    startDate: start.toISOString().split('T')[0],
    endDate: end.toISOString().split('T')[0]
  };
}

// ── Dashboard ────────────────────────────────────────────────
async function loadDashboard() {
  const { startDate, endDate } = getMonthRange(state.selectedMonth);
  const [summaryRes, reportRes, recentRes, budgetRes, catExpRes] = await Promise.all([
    API.transactions.getSummary(startDate, endDate),
    API.transactions.getReport(),
    API.transactions.getRecent(5),
    API.budgets.getAll(state.selectedMonth || undefined),
    API.transactions.getCategoryExpenses(startDate, endDate)
  ]);

  const s = summaryRes.data;
  const catMeta = getCatMeta();

  // Summary cards
  document.getElementById('summaryCards').innerHTML = `
    <div class="metric-card"><div class="m-label">Income</div><div class="m-value m-income">${fmt(s.totalIncome)}</div><div class="m-sub">This period</div></div>
    <div class="metric-card"><div class="m-label">Expenses</div><div class="m-value m-expense">${fmt(s.totalExpenses)}</div><div class="m-sub">${s.transactionCount} transactions</div></div>
    <div class="metric-card"><div class="m-label">Net Balance</div><div class="m-value m-balance" style="color:${parseFloat(s.netBalance)>=0?'#378ADD':'#E24B4A'}">${fmtSigned(s.netBalance)}</div></div>
    <div class="metric-card"><div class="m-label">Savings Rate</div><div class="m-value m-savings">${s.savingsRate}%</div><div class="m-sub">Avg monthly: ${fmt(s.avgMonthlyExpense)}</div></div>
  `;

  // Charts
  const monthly = reportRes.data?.monthly || [];
  renderTrendChart(monthly.slice(-6));
  renderDonutChart(catExpRes.data || {}, catMeta);

  // Top expenses
  const txRes = await API.transactions.getAll({ type: 'expense', startDate, endDate });
  const topEx = (txRes.data || []).sort((a, b) => parseFloat(b.amount) - parseFloat(a.amount)).slice(0, 5);
  document.getElementById('topExpensesList').innerHTML = topEx.length
    ? topEx.map(t => `
        <div class="top-item">
          <div class="top-icon" style="background:${catMeta[t.category]?.color||'#888'}18">${catMeta[t.category]?.icon||'•'}</div>
          <div class="top-info">
            <div class="top-name">${t.description}</div>
            <div class="top-sub">${fmtDate(t.date)} · ${t.category}</div>
          </div>
          <div class="top-amount" style="color:#D85A30">${fmt(t.amount)}</div>
        </div>`).join('')
    : '<div class="empty-state">No expenses this period</div>';

  // Budget alerts
  const budgets = budgetRes.data || [];
  const alerts = budgets.filter(b => b.percentageUsed >= 70);
  const alertsEl = document.getElementById('budgetAlerts');
  if (!alerts.length) {
    alertsEl.innerHTML = '<div class="alert-item alert-success">✓ All budgets on track</div>';
  } else {
    alertsEl.innerHTML = alerts.map(b => `
      <div class="alert-item ${b.status === 'danger' || b.status === 'over' ? 'alert-danger' : 'alert-warning'}">
        <span>${catMeta[b.category]?.icon || '!'}</span>
        <span><strong>${b.category}</strong> — ${b.percentageUsed.toFixed(0)}% used (${fmt(b.spent)} of ${fmt(b.monthlyLimit)})</span>
      </div>`).join('');
  }

  // Recent
  const recent = recentRes.data || [];
  document.getElementById('recentTxList').innerHTML = recent.map(t => `
    <div class="top-item">
      <div class="top-icon" style="background:${catMeta[t.category]?.color||'#888'}18">${catMeta[t.category]?.icon||'•'}</div>
      <div class="top-info">
        <div class="top-name">${t.description}</div>
        <div class="top-sub">${fmtDate(t.date)} · ${t.category}</div>
      </div>
      <div class="top-amount" style="color:${'income'===t.type?'#1D9E75':'#D85A30'}">${t.type==='income'?'+':'-'}${fmt(t.amount)}</div>
    </div>`).join('') || '<div class="empty-state">No recent transactions</div>';
}

// ── Transactions ─────────────────────────────────────────────
async function loadTransactions() {
  const { startDate, endDate } = getMonthRange(state.selectedMonth);
  const params = {
    type: document.getElementById('typeFilter')?.value || '',
    category: document.getElementById('catFilter')?.value || '',
    startDate: document.getElementById('dateFrom')?.value || startDate,
    endDate: document.getElementById('dateTo')?.value || endDate,
    keyword: document.getElementById('searchInput')?.value || ''
  };
  const res = await API.transactions.getAll(params);
  let data = res.data || [];

  // Sort
  data.sort((a, b) => {
    let av = a[state.sortField] || '', bv = b[state.sortField] || '';
    if (state.sortField === 'amount') { av = parseFloat(a.amount); bv = parseFloat(b.amount); }
    const r = av < bv ? -1 : av > bv ? 1 : 0;
    return state.sortDir === 'asc' ? r : -r;
  });

  state.totalTx = data.length;
  const start = state.currentPage * state.perPage;
  const slice = data.slice(start, start + state.perPage);
  const catMeta = getCatMeta();

  const tbody = document.getElementById('txTableBody');
  if (!slice.length) {
    tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state">No transactions found</div></td></tr>';
  } else {
    tbody.innerHTML = slice.map(t => {
      const cm = catMeta[t.category] || { icon: '•', color: '#888' };
      const tags = t.tags ? t.tags.split(',').map(g => g.trim()).filter(Boolean).map(g => `<span class="badge badge-tag">${g}</span>`).join('') : '';
      return `<tr>
        <td>${fmtDate(t.date)}</td>
        <td><strong>${t.description}</strong>${t.note ? `<br><small style="color:var(--text-muted)">${t.note}</small>` : ''}</td>
        <td><span class="badge" style="background:${cm.color}18;color:${cm.color}">${cm.icon} ${t.category}</span></td>
        <td><span class="badge ${t.type === 'income' ? 'badge-income' : 'badge-expense'}">${t.type}</span></td>
        <td style="font-weight:600;color:${t.type==='income'?'#1D9E75':'#D85A30'}">${t.type==='income'?'+':'-'}${fmt(t.amount)}</td>
        <td>${t.paymentMethod || ''}</td>
        <td>${tags}</td>
        <td style="white-space:nowrap">
          <button class="btn btn-outline btn-sm" onclick="editTransaction(${t.id})">✎ Edit</button>
        </td>
      </tr>`;
    }).join('');
  }

  // Pagination
  const pages = Math.max(1, Math.ceil(state.totalTx / state.perPage));
  document.getElementById('pagination').innerHTML = `
    <span>${state.totalTx} transactions</span>
    <div class="page-btns">
      <button class="page-btn" onclick="changePage(-1)" ${state.currentPage === 0 ? 'disabled' : ''}>‹ Prev</button>
      <span style="padding:4px 8px;font-size:12px">${state.currentPage + 1} / ${pages}</span>
      <button class="page-btn" onclick="changePage(1)" ${state.currentPage >= pages - 1 ? 'disabled' : ''}>Next ›</button>
    </div>
  `;

  // Populate category filter
  const catSel = document.getElementById('catFilter');
  if (catSel && catSel.options.length <= 1) {
    state.categories.forEach(c => {
      const o = document.createElement('option');
      o.value = c.name; o.textContent = `${c.icon || ''} ${c.name}`;
      catSel.appendChild(o);
    });
  }
}

function sortBy(field) {
  if (state.sortField === field) state.sortDir = state.sortDir === 'asc' ? 'desc' : 'asc';
  else { state.sortField = field; state.sortDir = 'desc'; }
  state.currentPage = 0;
  loadTransactions();
}

function changePage(delta) {
  state.currentPage += delta;
  loadTransactions();
}

// ── Add / Edit Transaction ───────────────────────────────────
async function editTransaction(id) {
  const res = await API.transactions.getById(id);
  const t = res.data;
  state.editId = id;
  document.getElementById('editId').value = id;
  document.getElementById('fDesc').value = t.description;
  document.getElementById('fAmount').value = t.amount;
  document.getElementById('fDate').value = t.date;
  document.getElementById('fType').value = t.type;
  populateCatOptions('fCategory', t.type, t.category);
  document.getElementById('fMethod').value = t.paymentMethod || 'Cash';
  document.getElementById('fTags').value = t.tags || '';
  document.getElementById('fNote').value = t.note || '';
  showPage('add');
}

async function saveTransaction() {
  const desc = document.getElementById('fDesc').value.trim();
  const amount = parseFloat(document.getElementById('fAmount').value);
  const date = document.getElementById('fDate').value;
  const type = document.getElementById('fType').value;
  const category = document.getElementById('fCategory').value;

  if (!desc || !amount || amount <= 0 || !date || !category) {
    showToast('Please fill all required fields', 'error'); return;
  }

  const data = {
    description: desc, amount, date, type, category,
    paymentMethod: document.getElementById('fMethod').value,
    tags: document.getElementById('fTags').value.trim(),
    note: document.getElementById('fNote').value.trim()
  };

  try {
    if (state.editId) {
      await API.transactions.update(state.editId, data);
      showToast('Transaction updated', 'success');
    } else {
      await API.transactions.create(data);
      showToast('Transaction added', 'success');
    }
    resetForm();
    showPage('transactions');
  } catch (e) { /* handled by apiFetch */ }
}

async function deleteTransaction() {
  if (!state.editId || !confirm('Delete this transaction?')) return;
  await API.transactions.delete(state.editId);
  showToast('Transaction deleted');
  resetForm();
  showPage('transactions');
}

function resetForm() {
  state.editId = null;
  ['fDesc', 'fAmount', 'fTags', 'fNote'].forEach(id => { const el = document.getElementById(id); if (el) el.value = ''; });
  const fDate = document.getElementById('fDate');
  if (fDate) fDate.value = new Date().toISOString().split('T')[0];
  const fType = document.getElementById('fType');
  if (fType) { fType.value = 'expense'; populateCatOptions('fCategory', 'expense'); }
  const fMethod = document.getElementById('fMethod');
  if (fMethod) fMethod.value = 'Cash';
}

// ── Budgets ──────────────────────────────────────────────────
async function loadBudgets() {
  const res = await API.budgets.getAll(state.selectedMonth || undefined);
  const budgets = res.data || [];
  const catMeta = getCatMeta();

  document.getElementById('budgetList').innerHTML = budgets.length
    ? budgets.map(b => {
        const pct = Math.min(b.percentageUsed, 100);
        const color = b.status === 'over' || b.status === 'danger' ? '#E24B4A' : b.status === 'warning' ? '#BA7517' : '#1D9E75';
        const cm = catMeta[b.category] || { icon: '•' };
        return `<div class="budget-item">
          <div class="budget-header">
            <span class="budget-name">${cm.icon} ${b.category} <span class="badge badge-${b.status}">${b.status}</span></span>
            <span class="budget-nums">${fmt(b.spent)} / ${fmt(b.monthlyLimit)} (${b.percentageUsed.toFixed(0)}%)</span>
          </div>
          <div class="budget-track"><div class="budget-fill" style="width:${pct}%;background:${color}"></div></div>
          <div style="font-size:11px;color:var(--text-muted);margin-top:3px">Remaining: ${fmt(b.remaining)}</div>
        </div>`;
      }).join('')
    : '<div class="empty-state">No budgets set yet</div>';

  // Populate budget category select
  populateCatOptions('bCategory', 'expense');
}

async function saveBudget() {
  const category = document.getElementById('bCategory').value;
  const monthlyLimit = parseFloat(document.getElementById('bLimit').value);
  if (!category || !monthlyLimit || monthlyLimit <= 0) { showToast('Enter category and limit', 'error'); return; }
  await API.budgets.save({ category, monthlyLimit });
  showToast('Budget saved', 'success');
  document.getElementById('bLimit').value = '';
  loadBudgets();
}

// ── Recurring ────────────────────────────────────────────────
async function loadRecurring() {
  const res = await API.recurring.getAll();
  const list = res.data || [];
  const catMeta = getCatMeta();

  document.getElementById('recurringList').innerHTML = list.length
    ? list.map(r => {
        const cm = catMeta[r.category] || { icon: '•', color: '#888' };
        const due = new Date(r.nextDueDate);
        const today = new Date(); today.setHours(0, 0, 0, 0);
        const overdue = due <= today;
        return `<div class="rec-item">
          <div class="rec-info">
            <div class="rec-name">${cm.icon} ${r.description}</div>
            <div class="rec-meta">${r.category} · ${r.frequency} · Next: <span style="color:${overdue?'#E24B4A':'inherit'}">${fmtDate(r.nextDueDate)}</span></div>
          </div>
          <div class="rec-amount" style="color:${'income'===r.type?'#1D9E75':'#D85A30'}">${r.type==='income'?'+':'-'}${fmt(r.amount)}</div>
          <div class="rec-actions">
            <button class="btn btn-success btn-sm" onclick="applyRecurring(${r.id})">Apply</button>
            <button class="btn btn-danger btn-sm" onclick="deleteRecurring(${r.id})">✕</button>
          </div>
        </div>`;
      }).join('')
    : '<div class="empty-state">No recurring transactions</div>';

  populateCatOptions('rCategory', 'expense');
}

async function saveRecurring() {
  const desc = document.getElementById('rDesc').value.trim();
  const amount = parseFloat(document.getElementById('rAmount').value);
  const nextDueDate = document.getElementById('rNextDate').value;
  if (!desc || !amount || !nextDueDate) { showToast('Fill all required fields', 'error'); return; }
  await API.recurring.create({
    description: desc, amount,
    category: document.getElementById('rCategory').value,
    type: document.getElementById('rType').value,
    frequency: document.getElementById('rFreq').value,
    paymentMethod: document.getElementById('rMethod').value,
    nextDueDate
  });
  showToast('Recurring added', 'success');
  ['rDesc', 'rAmount'].forEach(id => document.getElementById(id).value = '');
  loadRecurring();
}

async function applyRecurring(id) {
  await API.recurring.apply(id);
  showToast('Transaction applied', 'success');
  loadRecurring();
}

async function deleteRecurring(id) {
  if (!confirm('Delete this recurring transaction?')) return;
  await API.recurring.delete(id);
  showToast('Recurring deleted');
  loadRecurring();
}

// ── Reports ──────────────────────────────────────────────────
async function loadReports() {
  const [reportRes, catRes] = await Promise.all([
    API.transactions.getReport(),
    API.categories.getAll()
  ]);
  const report = reportRes.data || {};
  const catMeta = getCatMeta();
  const monthly = report.monthly || [];

  // Summary
  document.getElementById('reportSummary').innerHTML = `
    <div class="metric-card"><div class="m-label">Total Income</div><div class="m-value m-income">${fmt(report.totalIncome)}</div></div>
    <div class="metric-card"><div class="m-label">Total Expenses</div><div class="m-value m-expense">${fmt(report.totalExpenses)}</div></div>
    <div class="metric-card"><div class="m-label">Net Savings</div><div class="m-value m-balance">${fmt(report.netSavings)}</div></div>
    <div class="metric-card"><div class="m-label">Transactions</div><div class="m-value">${report.transactionCount}</div></div>
  `;

  renderBarChart(monthly.slice(-6));
  renderSavingsChart(monthly.slice(-6));

  // Category breakdown
  const catBreakdown = report.categoryBreakdown || [];
  const totalExp = catBreakdown.reduce((s, r) => s + parseFloat(r.total), 0) || 1;
  document.getElementById('catBreakdownReport').innerHTML = catBreakdown.map(r => {
    const cm = catMeta[r.category] || { icon: '•', color: '#888' };
    const pct = Math.round(parseFloat(r.total) / totalExp * 100);
    return `<div class="breakdown-row">
      <div class="breakdown-label">${cm.icon} ${r.category}</div>
      <div class="breakdown-bar-wrap"><div class="breakdown-bar" style="width:${pct}%;background:${cm.color}"></div></div>
      <div class="breakdown-value">${fmt(r.total)}</div>
      <div class="breakdown-pct">${pct}%</div>
    </div>`;
  }).join('') || '<div class="empty-state">No data</div>';

  // Top spending days
  const topDays = (report.topSpendingDays || []).slice(0, 8);
  document.getElementById('topDaysReport').innerHTML = topDays.map(d => `
    <div style="display:flex;justify-content:space-between;padding:7px 0;border-bottom:1px solid var(--border);font-size:13px">
      <span style="color:var(--text-muted)">${fmtDateLong(d.date)}</span>
      <span style="font-weight:600;color:#D85A30">${fmt(d.total)}</span>
    </div>`).join('') || '<div class="empty-state">No data</div>';

  // Payment methods
  const pm = report.paymentMethods || [];
  const pmTotal = pm.reduce((s, p) => s + parseInt(p.count), 0) || 1;
  document.getElementById('payMethodsReport').innerHTML = pm.map(p => {
    const pct = Math.round(parseInt(p.count) / pmTotal * 100);
    return `<div class="breakdown-row">
      <div class="breakdown-label">${p.method}</div>
      <div class="breakdown-bar-wrap"><div class="breakdown-bar" style="width:${pct}%;background:#378ADD"></div></div>
      <div class="breakdown-value">${p.count} txns</div>
      <div class="breakdown-pct">${pct}%</div>
    </div>`;
  }).join('') || '<div class="empty-state">No data</div>';
}

// ── Categories ───────────────────────────────────────────────
async function loadCategories() {
  const res = await API.categories.getAll();
  state.categories = res.data || [];
  populateCatOptions('fCategory', 'expense');
  populateCatOptions('rCategory', 'expense');
  return state.categories;
}

async function loadCategoriesPage() {
  await loadCategories();
  const catMeta = getCatMeta();
  document.getElementById('categoryList').innerHTML = state.categories.map(c => `
    <div class="cat-item">
      <div class="cat-icon-circle" style="background:${c.color}18">${c.icon || '•'}</div>
      <div style="flex:1">
        <div class="cat-name">${c.name}</div>
        <div class="cat-type">${c.type}</div>
      </div>
      <div style="width:14px;height:14px;border-radius:50%;background:${c.color};margin-right:8px"></div>
      <button class="btn btn-danger btn-sm" onclick="deleteCategory(${c.id})">✕</button>
    </div>`).join('') || '<div class="empty-state">No categories</div>';
}

async function saveCategory() {
  const name = document.getElementById('cName').value.trim();
  const icon = document.getElementById('cIcon').value.trim();
  const color = document.getElementById('cColor').value;
  const type = document.getElementById('cType').value;
  if (!name) { showToast('Category name required', 'error'); return; }
  await API.categories.create({ name, icon, color, type });
  showToast('Category added', 'success');
  document.getElementById('cName').value = '';
  document.getElementById('cIcon').value = '';
  loadCategoriesPage();
}

async function deleteCategory(id) {
  if (!confirm('Delete this category?')) return;
  await API.categories.delete(id);
  showToast('Category deleted');
  loadCategoriesPage();
  loadCategories();
}

// ── Helpers ──────────────────────────────────────────────────
function getCatMeta() {
  const m = {};
  (state.categories || []).forEach(c => { m[c.name] = { icon: c.icon, color: c.color, type: c.type }; });
  return m;
}

function populateCatOptions(selectId, type, selected) {
  const sel = document.getElementById(selectId);
  if (!sel) return;
  const prev = selected || sel.value;
  sel.innerHTML = '';
  const filtered = state.categories.filter(c => !type || c.type === 'both' || c.type === type);
  filtered.forEach(c => {
    const o = document.createElement('option');
    o.value = c.name; o.textContent = `${c.icon || ''} ${c.name}`;
    sel.appendChild(o);
  });
  if (prev) sel.value = prev;
}

function fmt(n) {
  if (n == null) return '₹0';
  const num = parseFloat(n);
  return '₹' + Math.round(Math.abs(num)).toLocaleString('en-IN');
}

function fmtSigned(n) {
  const num = parseFloat(n);
  return (num >= 0 ? '+' : '-') + fmt(n);
}

function fmtDate(str) {
  if (!str) return '';
  return new Date(str).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: '2-digit' });
}

function fmtDateLong(str) {
  if (!str) return '';
  return new Date(str).toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short' });
}

function showToast(msg, type = '') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = 'toast show' + (type ? ' toast-' + type : '');
  setTimeout(() => { t.className = 'toast'; }, 3000);
}
