(function () {
  const ctx = window.location.pathname.split('/')[1] || '';
  const api = `/${ctx}/api`;

  function el(id) { return document.getElementById(id); }
  function msg(id, text, err) {
    const n = el(id); if (!n) return;
    n.className = err ? 'error' : 'notice';
    n.textContent = text || '';
  }

  async function request(url, method, body) {
    const res = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: body ? JSON.stringify(body) : undefined
    });
    const text = await res.text();
    let data = {};
    try { data = text ? JSON.parse(text) : {}; } catch { data = { message: text }; }
    if (!res.ok) {
      let message = data.message || 'Request failed';
      if (typeof message === 'string' && message.toLowerCase().includes('<!doctype html')) {
        message = 'Server error. Check Tomcat/MySQL connection and try again.';
      }
      throw new Error(message);
    }
    return data;
  }

  function employeePayload(prefix) {
    return {
      empId: el(prefix + 'EmpId').value.trim(),
      role: el(prefix + 'Role').value,
      name: el(prefix + 'Name').value.trim(),
      dateOfBirth: el(prefix + 'Dob').value.trim(),
      salary: Number(el(prefix + 'Salary').value.trim()),
      address: el(prefix + 'Address').value.trim(),
      projectHandled: el(prefix + 'Project').value.trim()
    };
  }

  function renderEmployees(rows, bodyId) {
    const tbody = el(bodyId);
    if (!tbody) return;
    tbody.innerHTML = (rows || []).map(r => `
      <tr>
        <td>${r.id ?? ''}</td><td>${r.empId ?? ''}</td><td>${r.name ?? ''}</td><td>${r.role ?? ''}</td>
        <td>${r.dateOfBirth ?? ''}</td><td>${r.salary ?? ''}</td><td>${r.address ?? ''}</td><td>${r.projectHandled ?? ''}</td>
      </tr>
    `).join('');
  }

  function initSignup() {
    const form = el('signupForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const payload = {
        fullName: el('fullName').value.trim(),
        email: el('email').value.trim(),
        password: el('password').value.trim(),
        dateOfBirth: el('dateOfBirth').value.trim(),
        empId: el('empId').value.trim(),
        address: el('address').value.trim(),
        role: el('role').value
      };
      try {
        const out = await request(`${api}/auth/signup`, 'POST', payload);
        alert((out.message || 'created').toUpperCase());
        window.location.href = `/${ctx}/signin.html`;
      } catch (err) {
        msg('signupMsg', err.message, true);
      }
    });
  }

  function initSignin() {
    const form = el('signinForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const out = await request(`${api}/auth/signin`, 'POST', {
          identifier: el('identifier').value.trim(),
          password: el('signinPassword').value.trim()
        });
        sessionStorage.setItem('emp_name', out.fullName || '');
        sessionStorage.setItem('emp_id', out.empId || '');
        window.location.href = `/${ctx}/main.html`;
      } catch (err) {
        msg('signinMsg', err.message, true);
      }
    });

    const clear = el('clearSigninBtn');
    if (clear) clear.addEventListener('click', () => { form.reset(); msg('signinMsg', '', false); });
  }

  function initMain() {
    if (!el('goAdd')) return;
    el('whoami').textContent = `Logged in: ${sessionStorage.getItem('emp_name') || ''} (${sessionStorage.getItem('emp_id') || ''})`;
    el('goAdd').onclick = () => window.location.href = `/${ctx}/add.html`;
    el('goRetrieve').onclick = () => window.location.href = `/${ctx}/retrieve.html`;
    el('goUpdate').onclick = () => window.location.href = `/${ctx}/update.html`;
    el('goLogs').onclick = () => window.location.href = `/${ctx}/logs.html`;
  }

  function initAdd() {
    const form = el('employeeForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        await request(`${api}/employees`, 'POST', employeePayload('e'));
        msg('employeeMsg', 'Saved in database', false);
        form.reset();
      } catch (err) {
        msg('employeeMsg', err.message, true);
      }
    });
  }

  function initRetrieve() {
    if (!el('searchByEmpBtn')) return;

    el('searchByEmpBtn').onclick = async () => {
      try {
        const empId = el('searchEmpId').value.trim();
        const rows = await request(`${api}/employees?empId=${encodeURIComponent(empId)}`, 'GET');
        renderEmployees(rows, 'employeeTableBody');
        msg('retrieveMsg', 'Data loaded', false);
      } catch (err) {
        msg('retrieveMsg', err.message, true);
      }
    };

    el('showAllBtn').onclick = async () => {
      try {
        const rows = await request(`${api}/employees`, 'GET');
        renderEmployees(rows, 'employeeTableBody');
        msg('retrieveMsg', `Loaded full table (${rows.length} rows)`, false);
      } catch (err) {
        msg('retrieveMsg', err.message, true);
      }
    };
  }

  function initUpdate() {
    const form = el('updateForm');
    if (!form) return;

    el('loadForUpdateBtn').onclick = async () => {
      try {
        const name = el('updateSearchName').value.trim();
        const rows = await request(`${api}/employees?name=${encodeURIComponent(name)}`, 'GET');
        if (!rows.length) {
          msg('updateMsg', 'No matching name found', true);
          return;
        }
        const r = rows[0];
        el('uEmpId').value = r.empId || '';
        el('uRole').value = r.role || 'Developer';
        el('uName').value = r.name || '';
        el('uDob').value = r.dateOfBirth || '';
        el('uSalary').value = r.salary ?? '';
        el('uAddress').value = r.address || '';
        el('uProject').value = r.projectHandled || '';
        msg('updateMsg', 'Loaded. Edit fields and click Update and Save.', false);
      } catch (err) {
        msg('updateMsg', err.message, true);
      }
    };

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        await request(`${api}/employees`, 'POST', employeePayload('u'));
        msg('updateMsg', 'Updated in database', false);
      } catch (err) {
        msg('updateMsg', err.message, true);
      }
    });
  }

  function initLogs() {
    const btn = el('loadLogsBtn');
    if (!btn) return;

    btn.onclick = async () => {
      try {
        const rows = await request(`${api}/signin-logs`, 'GET');
        el('logTableBody').innerHTML = rows.map(r => `
          <tr><td>${r.id}</td><td>${r.empId}</td><td>${r.fullName}</td><td>${r.signinTime}</td></tr>
        `).join('');
        msg('logsMsg', 'Signin table loaded from database', false);
      } catch (err) {
        msg('logsMsg', err.message, true);
      }
    };
  }

  initSignup();
  initSignin();
  initMain();
  initAdd();
  initRetrieve();
  initUpdate();
  initLogs();
})();
