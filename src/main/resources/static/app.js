const API = '/api';
const THEME_KEY = 'study_planner_theme';
let alertTimer = null;

function applyTheme(theme) {
  const isDark = theme === 'dark';
  document.body.classList.toggle('dark', isDark);
  const btn = document.getElementById('themeToggle');
  if (btn) {
    btn.textContent = isDark ? 'Light Theme' : 'Dark Theme';
  }
}

function initTheme() {
  const saved = localStorage.getItem(THEME_KEY) || 'light';
  applyTheme(saved);
  const btn = document.getElementById('themeToggle');
  if (btn) {
    btn.addEventListener('click', () => {
      const next = document.body.classList.contains('dark') ? 'light' : 'dark';
      localStorage.setItem(THEME_KEY, next);
      applyTheme(next);
    });
  }
}

function showAlert(msg, type = 'ok') {
  const el = document.getElementById('alert');
  el.textContent = msg;
  el.className = 'alert ' + type;
  if (alertTimer) clearTimeout(alertTimer);
  alertTimer = setTimeout(() => {
    el.className = 'alert';
    el.textContent = '';
  }, 4000);
}

async function apiRequest(url, options = {}) {
  try {
    const res = await fetch(url, options);
    if (!res.ok) {
      let errMsg = `Request failed (${res.status})`;
      try {
        const errBody = await res.json();
        errMsg = errBody.error || JSON.stringify(errBody.details || errBody);
      } catch (_) {}
      throw new Error(errMsg);
    }
    if (res.status === 204) return null;
    return await res.json();
  } catch (e) {
    showAlert(e.message || 'Backend unreachable', 'error');
    throw e;
  }
}

async function loadSubjects() {
  const subjects = await apiRequest(`${API}/subjects`);
  const select = document.getElementById('taskSubjectId');
  const filterSub = document.getElementById('filterSubject');
  const currentSub = select.value;
  const currentFilter = filterSub.value;

  select.innerHTML = '';
  filterSub.innerHTML = '<option value="">All Subjects</option>';

  subjects.forEach(s => {
    const opt1 = document.createElement('option');
    opt1.value = s.id;
    opt1.textContent = `${s.name} (${s.semester})`;
    select.appendChild(opt1);

    const opt2 = document.createElement('option');
    opt2.value = s.id;
    opt2.textContent = s.name;
    filterSub.appendChild(opt2);
  });

  if (currentSub) select.value = currentSub;
  if (currentFilter) filterSub.value = currentFilter;
}

async function loadTasks() {
  const status = document.getElementById('filterStatus').value;
  const subjectId = document.getElementById('filterSubject').value;
  const params = new URLSearchParams();
  if (status) params.append('status', status);
  if (subjectId) params.append('subjectId', subjectId);

  const query = params.toString() ? `?${params.toString()}` : '';
  const tasks = await apiRequest(`${API}/tasks${query}`);
  const tbody = document.getElementById('tasksBody');
  tbody.innerHTML = '';

  tasks.forEach(t => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>${t.id}</td>
      <td>${t.title}</td>
      <td>${t.subject ? t.subject.name : ''}</td>
      <td>${t.dueDate}</td>
      <td>${t.status}</td>
      <td>
        <button class="edit">Edit</button>
        <button class="danger">Delete</button>
      </td>
    `;
    tr.querySelector('.edit').addEventListener('click', () => startEdit(t));
    tr.querySelector('.danger').addEventListener('click', () => deleteTask(t.id));
    tbody.appendChild(tr);
  });
}

function renderBars(containerId, obj, total) {
  const el = document.getElementById(containerId);
  el.innerHTML = '';
  const entries = Object.entries(obj || {});
  if (!entries.length) {
    el.textContent = 'No data yet.';
    return;
  }
  entries.forEach(([k, v]) => {
    const pct = total > 0 ? Math.round((v / total) * 100) : 0;
    const div = document.createElement('div');
    div.className = 'bar-row';
    div.innerHTML = `
      <div class="bar-label"><strong>${k}</strong><span>${v} (${pct}%)</span></div>
      <div class="bar-wrap"><div class="bar" style="width:${pct}%"></div></div>
    `;
    el.appendChild(div);
  });
}

async function loadSummary() {
  const s = await apiRequest(`${API}/summary`);
  renderBars('statusSummary', s.byStatus, s.totalTasks || 0);
  renderBars('subjectSummary', s.bySubject, s.totalTasks || 0);
}

function startEdit(task) {
  document.getElementById('taskId').value = task.id;
  document.getElementById('taskTitle').value = task.title;
  document.getElementById('taskDueDate').value = task.dueDate;
  document.getElementById('taskStatus').value = task.status;
  if (task.subject) document.getElementById('taskSubjectId').value = task.subject.id;
  document.getElementById('taskFormTitle').textContent = `Edit Task #${task.id}`;
  document.getElementById('cancelEditBtn').style.display = 'inline-block';
}

function resetTaskForm() {
  document.getElementById('taskId').value = '';
  document.getElementById('taskForm').reset();
  document.getElementById('taskFormTitle').textContent = 'Create Task';
  document.getElementById('cancelEditBtn').style.display = 'none';
}

document.getElementById('cancelEditBtn').addEventListener('click', resetTaskForm);

document.getElementById('subjectForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const payload = {
    name: document.getElementById('subjectName').value.trim(),
    semester: document.getElementById('subjectSemester').value.trim()
  };
  await apiRequest(`${API}/subjects`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  document.getElementById('subjectForm').reset();
  showAlert('Subject created');
  await refreshAll();
});

document.getElementById('taskForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const id = document.getElementById('taskId').value;
  const subjectId = document.getElementById('taskSubjectId').value;
  const payload = {
    title: document.getElementById('taskTitle').value.trim(),
    dueDate: document.getElementById('taskDueDate').value,
    status: document.getElementById('taskStatus').value
  };

  if (id) {
    await apiRequest(`${API}/tasks/${id}?subjectId=${subjectId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    showAlert('Task updated');
  } else {
    await apiRequest(`${API}/tasks?subjectId=${subjectId}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    showAlert('Task created');
  }
  resetTaskForm();
  await refreshAll();
});

async function deleteTask(id) {
  await apiRequest(`${API}/tasks/${id}`, { method: 'DELETE' });
  showAlert('Task deleted');
  await refreshAll();
}

document.getElementById('filterStatus').addEventListener('change', loadTasks);
document.getElementById('filterSubject').addEventListener('change', loadTasks);

async function refreshAll() {
  await loadSubjects();
  await loadTasks();
  await loadSummary();
}

initTheme();
refreshAll();