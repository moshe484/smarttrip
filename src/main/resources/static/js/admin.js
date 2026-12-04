const $ = id => document.getElementById(id), content = $('content');
let me, schools = [], view = 'dashboard', schoolId = null, generation = 0;
const roles = ['SCHOOL_ADMIN', 'PRINCIPAL', 'TRIP_COORDINATOR', 'SOCIAL_COORDINATOR', 'GRADE_COORDINATOR', 'SECRETARY', 'VIEWER'];
const types = ['DEMO', 'BASIC', 'PROFESSIONAL', 'PREMIUM'], statuses = ['ACTIVE', 'EXPIRED', 'SUSPENDED', 'CANCELLED'];
const labels = { SCHOOL_ADMIN: 'מנהל מערכת בית ספר', PRINCIPAL: 'מנהל בית ספר', TRIP_COORDINATOR: 'רכז טיולים', SOCIAL_COORDINATOR: 'רכז חברתי', GRADE_COORDINATOR: 'רכז שכבה', SECRETARY: 'מזכירות', VIEWER: 'צפייה', DEMO: 'דמו', BASIC: 'בסיסי', PROFESSIONAL: 'מקצועי', PREMIUM: 'פרימיום', ACTIVE: 'פעיל', EXPIRED: 'פג תוקף', SUSPENDED: 'מושהה', CANCELLED: 'מבוטל' };
function el(tag, text, cls) { const n = document.createElement(tag); if (text != null)
    n.textContent = text; if (cls)
    n.className = cls; return n; }
function button(text, fn) { const b = el('button', text); b.type = 'button'; b.onclick = fn; return b; }
async function csrf() { const r = await fetch('/api/csrf', { cache: 'no-store' }); if (!r.ok)
    throw Error('לא ניתן לקבל אסימון אבטחה'); return r.json(); }
async function api(path, method = 'GET', body) { const headers = { Accept: 'application/json' }; if (method !== 'GET') {
    const c = await csrf();
    headers[c.headerName] = c.token;
    headers['Content-Type'] = 'application/json';
} const r = await fetch(path, { method, headers, cache: 'no-store', ...(body === undefined ? {} : { body: JSON.stringify(body) }) }); if (r.status === 401) {
    location.replace('/login.html');
    throw Error('נדרשת התחברות');
} const t = await r.text(); let data; try {
    data = JSON.parse(t);
}
catch {
    data = null;
} if (!r.ok)
    throw Error(data?.message || `הפעולה נכשלה (${r.status})`); return data; }
const path = () => view === 'schools' ? '/api/schools' : `/api/schools/${schoolId}/${view}`;
const fields = { schools: [['name', 'שם בית ספר', 'text', 150, true], ['schoolCode', 'סמל מוסד', 'text', 30, true], ['city', 'עיר', 'text', 100], ['address', 'כתובת', 'text', 250], ['phone', 'טלפון', 'text', 30], ['email', 'דוא״ל', 'email', 150], ['principalName', 'מנהל', 'text', 150], ['active', 'פעיל', 'bool']], licenses: [['licenseType', 'סוג רישיון', types], ['status', 'סטטוס', statuses], ['startAt', 'תחילה (זמן מקומי)', 'datetime-local', 0, true], ['endAt', 'סיום (זמן מקומי)', 'datetime-local', 0, true], ['maxUsers', 'מגבלת משתמשים', 'number', 0, true], ['monthlyPrice', 'מחיר חודשי ₪', 'number', 0, true], ['notes', 'הערות', 'text', 1000]], users: [['username', 'שם משתמש', 'text', 100, true], ['fullName', 'שם מלא', 'text', 150, true], ['email', 'דוא״ל', 'email', 150], ['phone', 'טלפון', 'text', 30], ['role', 'הרשאה', roles], ['enabled', 'פעיל', 'bool']] };
function localDate(v) { const d = new Date(v); return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16); }
function inputField(parent, [key, title, type, max, required], value) { const l = el('label', title); let i; if (Array.isArray(type) || type === 'bool') {
    i = el('select');
    for (const v of type === 'bool' ? ['true', 'false'] : type) {
        const o = el('option', v === 'true' ? 'כן' : v === 'false' ? 'לא' : labels[v] || v);
        o.value = v;
        i.append(o);
    }
    if (value != null)
        i.value = String(value);
}
else {
    i = el('input');
    i.type = type;
    i.required = !!required;
    if (max)
        i.maxLength = max;
    if (type === 'number') {
        i.min = key === 'maxUsers' ? 1 : 0;
        i.step = key === 'monthlyPrice' ? '0.01' : '1';
    }
    if (type === 'password') {
        i.minLength = 1;
        i.autocomplete = 'new-password';
    }
    if (value != null)
        i.value = type === 'datetime-local' ? localDate(value) : value;
} i.name = key; l.append(i); parent.append(l); return i; }
function editor(row) { const mode = view, url = path(); $('fields').replaceChildren(); $('editError').textContent = ''; $('editTitle').textContent = row ? 'עריכת רשומה' : 'יצירת רשומה'; const specs = [...fields[mode]]; if (mode === 'users' && !row)
    specs.push(['password', 'סיסמה ראשונית', 'password', 128, true]); const defaults = { active: true, enabled: true, licenseType: 'DEMO', status: 'ACTIVE', maxUsers: 5, monthlyPrice: 0, startAt: new Date().toISOString(), endAt: new Date(Date.now() + 14 * 86400000).toISOString() }; for (const f of specs)
    inputField($('fields'), f, (row || defaults)[f[0]]); if(mode==='users' && !row){const pw=$('editform').elements.password;const show=el('input');show.type='checkbox';const l=el('label','הצגת סיסמה ראשונית');l.prepend(show);$('fields').append(l);show.onchange=()=>pw.type=show.checked?'text':'password';} if(mode==='licenses' && !row) { const f=$('editform'); f.elements.licenseType.onchange=()=>applyPlan(f); } $('editform').onsubmit = async (e) => { e.preventDefault(); const data = {}; for (const [k, , t] of specs) {
    const v = e.target.elements[k].value;
    data[k] = t === 'bool' ? v === 'true' : t === 'number' ? Number(v) : t === 'datetime-local' ? new Date(v).toISOString() : v;
} if (mode === 'licenses' && data.endAt <= data.startAt) {
    $('editError').textContent = 'מועד הסיום חייב להיות אחרי ההתחלה';
    return;
} $('save').disabled = true; $('close').disabled = true; try {
    await api(url + (row ? '/' + row.id : ''), row ? 'PUT' : 'POST', data);
    $('editor').close();
    $('editform').reset();
    await render();
}
catch (err) {
    $('editError').textContent = err.message;
}
finally {
    $('save').disabled = false;
    $('close').disabled = false;
} }; $('editor').showModal(); }
$('close').onclick = () => { $('editor').close(); $('editform').reset(); };
$('editor').addEventListener('cancel', e => { if ($('save').disabled)
    e.preventDefault(); });
function table(rows, cols, edit) { const wrap = el('div', null, 'tablewrap'), t = el('table'), h = el('thead'), hr = el('tr'); for (const [, label] of cols)
    hr.append(el('th', label)); if (edit)
    hr.append(el('th', 'פעולות')); h.append(hr); t.append(h); const b = el('tbody'); for (const row of rows) {
    const tr = el('tr');
    for (const [k, , format] of cols)
        tr.append(el('td', format ? format(row[k]) : String(row[k] ?? '—')));
    if (edit) {
        const td = el('td');
        if (me.role === 'SCHOOL_ADMIN' && view === 'users' && String(row.id) === String(me.id))
            td.textContent = 'החשבון שלי';
        else
            { td.append(button('עריכה', () => editor(row))); if(view === 'users' && ['SUPER_ADMIN','SCHOOL_ADMIN'].includes(me.role)) td.append(button('שם משתמש וסיסמה', () => credentialsForm(row))); }
        tr.append(td);
    }
    b.append(tr);
} t.append(b); wrap.append(t); if (!rows.length)
    wrap.append(el('p', 'אין רשומות להצגה')); return wrap; }
const yes = v => v ? 'כן' : 'לא', label = v => labels[v] || v, date = v => v ? new Date(v).toLocaleString('he-IL') : '—';
async function render() { planning = null;  if(view === 'account'){ ++generation; credentialsForm(null); return; } if (me.role === 'SCHOOL_ADMIN')
    return renderSchool(); if (['PRINCIPAL', 'TRIP_COORDINATOR', 'SOCIAL_COORDINATOR'].includes(me.role))
    return renderCoordinator(); const ticket = ++generation; content.replaceChildren(el('p', 'טוען נתונים…')); $('message').textContent = ''; try {
    schools = await api('/api/schools');
    if (ticket !== generation)
        return;
    if (!schools.some(s => String(s.id) === String(schoolId)))
        schoolId = schools[0]?.id ?? null;
    const titles = { dashboard: 'לוח בקרה', schools: 'ניהול בתי ספר', licenses: 'ניהול רישיונות', users: 'ניהול משתמשים' };
    $('heading').textContent = titles[view];
    if (view === 'licenses') { await renderLicenseAdmin(ticket); return; }
    if (view === 'dashboard') {
        const all = await Promise.all(schools.map(async (s) => ({ licenses: await api(`/api/schools/${s.id}/licenses`), users: await api(`/api/schools/${s.id}/users`) })));
        if (ticket !== generation)
            return;
        const licenses = all.flatMap(x => x.licenses), users = all.flatMap(x => x.users);
        const grid = el('div', null, 'metrics');
        for (const [n, v] of [['בתי ספר', schools.length], ['בתי ספר פעילים', schools.filter(x => x.active).length], ['רישיונות בתוקף', licenses.filter(x => x.valid).length], ['משתמשים בבתי ספר', users.length], ['רישיונות דמו בתוקף', licenses.filter(x => x.valid && x.licenseType === 'DEMO').length]]) {
            const m = el('div', n, 'metric');
            m.append(el('strong', v));
            grid.append(m);
        }
        const validPaid=licenses.filter(l=>l.valid&&l.licenseType!=='DEMO'&&schools.some(s=>s.active&&String(s.id)===String(l.schoolId))); const revenue=el('div','ערך מנויים חודשי משוער','metric'); revenue.append(el('strong',money(validPaid.reduce((n,l)=>n+cents(l.monthlyPrice),0)/100))); grid.append(revenue); content.replaceChildren(grid, el('h2', 'בתי ספר במערכת'), table(schools, [['name', 'שם'], ['schoolCode', 'סמל מוסד'], ['active', 'פעיל', yes]], false));
        return;
    }
    const toolbar = el('div', null, 'toolbar');
    if (view !== 'schools') {
        const select = el('select');
        select.setAttribute('aria-label', 'בחירת בית ספר');
        for (const s of schools) {
            const o = el('option', s.name);
            o.value = s.id;
            select.append(o);
        }
        select.value = schoolId;
        select.onchange = () => { schoolId = select.value; render(); };
        toolbar.append(select);
        if (schoolId == null) {
            content.replaceChildren(el('p', 'יש ליצור בית ספר תחילה'));
            return;
        }
    }
    const rows = view === 'schools' ? schools : await api(path());
    if (ticket !== generation)
        return;
    const cols = view === 'schools' ? [['name', 'שם'], ['schoolCode', 'סמל מוסד'], ['city', 'עיר'], ['active', 'פעיל', yes]] : view === 'licenses' ? [['licenseType', 'סוג', label], ['status', 'סטטוס', label], ['startAt', 'תחילה', date], ['endAt', 'סיום', date], ['maxUsers', 'מגבלה'], ['monthlyPrice', 'מחיר'], ['valid', 'בתוקף', yes]] : [['username', 'שם משתמש'], ['fullName', 'שם מלא'], ['role', 'הרשאה', label], ['enabled', 'פעיל', yes], ['mustChangePassword', 'החלפת סיסמה', yes]];
    const search = el('input');
    search.placeholder = 'חיפוש';
    search.setAttribute('aria-label', 'חיפוש');
    const area = el('div');
    const draw = () => area.replaceChildren(table(rows.filter(r => cols.some(([k, , f]) => String(f ? f(r[k]) : r[k] ?? '').toLowerCase().includes(search.value.toLowerCase()))), cols, true));
    search.oninput = draw;
    toolbar.append(search, button('הוספה', () => editor(null)));
    content.replaceChildren(toolbar, area);
    draw();
}
catch (e) {
    if (ticket === generation) {
        content.replaceChildren();
        $('message').textContent = e.message;
    }
} }
function passwordForm() { $('heading').textContent = me.mustChangePassword ? 'החלפת סיסמה חובה' : 'שינוי סיסמה'; const f = el('form', null, 'panel'); const old = inputField(f, ['currentPassword', 'סיסמה נוכחית', 'password', 128, true]); old.minLength = 1; old.autocomplete = 'current-password'; const n = inputField(f, ['newPassword', 'סיסמה חדשה', 'password', 128, true]); const c = inputField(f, ['confirm', 'אימות סיסמה', 'password', 128, true]); const b = el('button', 'שמירת סיסמה'); f.append(b); f.onsubmit = async (e) => { e.preventDefault(); if (n.value !== c.value) {
    $('message').textContent = 'הסיסמאות אינן תואמות';
    return;
} b.disabled = true; try {
    await api('/api/me/password', 'POST', { currentPassword: old.value, newPassword: n.value });
    f.reset();
    location.replace('/login.html');
}
catch (err) {
    $('message').textContent = err.message;
}
finally {
    b.disabled = false;
} }; content.replaceChildren(f); }
async function boot() { try {
    me = await api('/api/me');
    $('identity').textContent = me.fullName;
    $('nav').hidden = true;
    $('message').textContent = '';
    if (me.mustChangePassword) {
        passwordForm();
        return;
    }
    if(me.role!=='SUPER_ADMIN'){ const state=await api('/api/me?subscription=true'); if(!state.active){showBlockedSubscription(state);return;} }
    if (me.role === 'SCHOOL_ADMIN') {
        schoolId = me.schoolId;
        view = 'dashboard';
        $('nav').replaceChildren(...[['dashboard', 'לוח בקרה'], ['profile', 'פרטי בית הספר'], ['licenses', 'הרישיון שלי'], ['users', 'ניהול משתמשים'], ['structure', 'שכבות וכיתות'], ['events', 'טיולים ואירועים'], ['suppliers', 'ספקים'], ['calendar', 'לוח שנה'], ['tasks', 'משימות ותזכורות'], ['reports', 'מרכז דוחות'], ['password', 'שינוי סיסמה'], ['account', 'החשבון שלי']].map(([key, title]) => { const b = el('button', title); b.dataset.view = key; return b; }));
        $('nav').hidden = false;
        await render();
        return;
    }
    if (['PRINCIPAL', 'TRIP_COORDINATOR', 'SOCIAL_COORDINATOR'].includes(me.role)) {
        schoolId = me.schoolId;
        view = 'events';
        $('nav').replaceChildren(...[['events', 'טיולים ואירועים'], ['suppliers', 'ספקים'], ['calendar', 'לוח שנה'], ['tasks', 'משימות ותזכורות'], ['reports', 'מרכז דוחות'], ['password', 'שינוי סיסמה'], ['account', 'החשבון שלי']].map(([key, title]) => { const b = el('button', title); b.dataset.view = key; return b; }));
        $('nav').hidden = false;
        await render();
        return;
    }
    if (me.role !== 'SUPER_ADMIN') {
        $('heading').textContent = 'ברוכים הבאים';
        content.replaceChildren(el('p', 'ממשק התפקיד שלך יתווסף בשלבים הבאים.'));
        return;
    }
    $('nav').hidden = false;
    await render();
}
catch (e) {
    $('message').textContent = e.message;
} }
$('nav').onclick = e => { if (e.target.dataset.view) {
    view = e.target.dataset.view;
    render();
} };
$('logout').onclick = async () => { try {
    const c = await csrf();
    const r = await fetch('/logout', { method: 'POST', headers: { [c.headerName]: c.token } });
    if (!r.ok)
        throw Error('ההתנתקות נכשלה');
    location.replace('/login.html?logout');
}
catch (e) {
    $('message').textContent = e.message;
} };
// SCHOOL_ADMIN: all requests are scoped to the authenticated user's school.
async function renderSchool() {
    const ticket = ++generation;
    const current = view;
    const root = `/api/schools/${me.schoolId}`;
    $('message').textContent = '';
    content.replaceChildren(el('p', 'טוען נתונים…'));
    try {
        if (current === 'password') {
            passwordForm();
            return;
        }
        const school = await api(root);
        if (ticket !== generation)
            return;
        $('identity').textContent = `${me.fullName} | ${school.name}`;
        const titles = { dashboard: 'לוח בקרה בית ספרי', profile: 'פרטי בית הספר', licenses: 'הרישיון שלי', users: 'ניהול משתמשים', structure: 'ניהול שכבות וכיתות', events: 'ניהול טיולים ואירועים' };
        $('heading').textContent = titles[current];
        if (current === 'calendar') { await renderCalendar(root, ticket); return; }
        if (current === 'reports') { await renderReports(root, ticket); return; }
        if (current === 'tasks') { await renderTaskCenter(root, ticket); return; }
        if (current === 'suppliers') {
            await renderSuppliers(root, ticket);
            return;
        }
        if (current === 'events') {
            await renderEvents(root, ticket);
            return;
        }
        if (current === 'structure') {
            await renderStructure(root, ticket);
            return;
        }
        if (current === 'profile') {
            const panel = el('div', null, 'panel');
            for (const [key, title] of [['name', 'שם בית הספר'], ['schoolCode', 'סמל מוסד'], ['city', 'עיר'], ['address', 'כתובת'], ['phone', 'טלפון'], ['email', 'דוא״ל'], ['principalName', 'מנהל']]) {
                panel.append(el('p', `${title}: ${school[key] || '—'}`));
            }
            content.replaceChildren(panel);
            return;
        }
        if (current === 'licenses') {
            const licenses = await api(root + '/licenses');
            if (ticket !== generation)
                return;
            content.replaceChildren(subscriptionNotice(licenses.find(l=>l.valid)),table(licenses, [['licenseType', 'סוג', label], ['status', 'סטטוס', label], ['startAt', 'תחילה', date], ['endAt', 'סיום', date], ['maxUsers', 'מגבלה'], ['valid', 'בתוקף', yes]], false));
            return;
        }
        if (current === 'dashboard') {
            const [users, licenses, grades, classes, events] = await Promise.all(['users', 'licenses', 'grades', 'classes', 'events'].map(x => api(root + '/' + x)));
            if (ticket !== generation)
                return;
            const active = users.filter(u => u.enabled).length;
            const license = licenses.find(l => l.valid);
            const grid = el('div', null, 'metrics');
            for (const [title, value] of [['משתמשים פעילים', active], ['רישיון', license ? label(license.licenseType) : 'לא פעיל'], ['שכבות', grades.length], ['כיתות', classes.length], ['טיולים ואירועים', events.length]]) {
                const metric = el('div', title, 'metric');
                metric.append(el('strong', value));
                grid.append(metric);
            }
            const panel = el('div', null, 'panel');
            panel.append(el('h2', school.name), el('p', license ? `משתמשים פעילים: ${active} מתוך ${license.maxUsers} | תוקף: ${date(license.endAt)}` : 'אין רישיון בתוקף'));
            content.replaceChildren(grid, panel);
            return;
        }
        if (current === 'users') {
            const users = await api(root + '/users');
            if (ticket !== generation)
                return;
            const toolbar = el('div', null, 'toolbar');
            const search = el('input');
            search.placeholder = 'חיפוש משתמש';
            search.setAttribute('aria-label', 'חיפוש משתמש');
            const area = el('div');
            const cols = [['username', 'שם משתמש'], ['fullName', 'שם מלא'], ['role', 'הרשאה', label], ['enabled', 'פעיל', yes], ['mustChangePassword', 'החלפת סיסמה', yes]];
            const draw = () => area.replaceChildren(table(users.filter(u => [u.username, u.fullName, label(u.role)].some(v => String(v).toLowerCase().includes(search.value.toLowerCase()))), cols, true));
            search.oninput = draw;
            toolbar.append(search, button('הוספת משתמש', () => editor(null)));
            content.replaceChildren(toolbar, area);
            draw();
        }
    }
    catch (error) {
        if (ticket === generation) {
            content.replaceChildren();
            $('message').textContent = error.message;
        }
    }
}
// Stage 9.4: school structure, using the existing scoped REST API.
async function renderStructure(root, ticket) {
    const [grades, classes] = await Promise.all([api(root + '/grades'), api(root + '/classes')]);
    if (ticket !== generation)
        return;
    grades.sort((a, b) => a.gradeNumber - b.gradeNumber);
    const metrics = el('div', null, 'metrics');
    for (const [name, value] of [['שכבות', grades.length], ['כיתות', classes.length], ['תלמידים בכיתות פעילות', classes.filter(c => c.active && grades.some(g => g.id === c.gradeLevelId && g.active)).reduce((n, c) => n + c.studentCount, 0)]]) {
        const m = el('div', name, 'metric');
        m.append(el('strong', value));
        metrics.append(m);
    }
    const toolbar = el('div', null, 'toolbar structure-toolbar');
    const search = el('input');
    search.placeholder = 'חיפוש שכבה, כיתה או מחנך';
    search.setAttribute('aria-label', search.placeholder);
    toolbar.append(search, button('הוספת שכבה', () => structureEditor(root, 'grades', null, grades)));
    const addClass = button('הוספת כיתה', () => structureEditor(root, 'classes', null, grades));
    addClass.disabled = !grades.some(g => g.active);
    toolbar.append(addClass);
    const area = el('div', null, 'grade-list');
    function draw() {
        area.replaceChildren();
        const q = search.value.trim().toLowerCase();
        for (const grade of grades) {
            const all = classes.filter(c => c.gradeLevelId === grade.id).sort((a, b) => a.classNumber - b.classNumber);
            const matches = v => String(v ?? '').toLowerCase().includes(q);
            const visible = matches(grade.name) || matches(grade.gradeNumber) ? all : all.filter(c => [c.name, c.teacherName, c.classNumber].some(matches));
            if (q && !matches(grade.name) && !matches(grade.gradeNumber) && !visible.length)
                continue;
            const card = el('article', null, 'grade-card');
            const header = el('div', null, 'grade-header');
            const info = el('div');
            info.append(el('h2', grade.name), el('p', `${all.length} כיתות · ${all.reduce((n, c) => n + c.studentCount, 0)} תלמידים רשומים · ${grade.active ? 'פעילה' : 'לא פעילה'}`));
            header.append(info, button('עריכת שכבה', () => structureEditor(root, 'grades', grade, grades)));
            const add = button('הוספת כיתה', () => structureEditor(root, 'classes', null, grades, grade.id));
            add.disabled = !grade.active;
            header.append(add);
            card.append(header);
            const grid = el('div', null, 'class-grid');
            for (const c of visible) {
                const tile = el('div', null, 'class-card');
                tile.append(el('h3', c.name), el('p', `מחנך/ת: ${c.teacherName || 'לא הוגדר'}`), el('p', `${c.studentCount} תלמידים`), el('p', c.active && grade.active ? 'פעילה' : 'לא פעילה או שכבה מושבתת', 'class-status'), button('עריכת כיתה', () => structureEditor(root, 'classes', c, grades)));
                grid.append(tile);
            }
            if (!visible.length)
                grid.append(el('p', 'אין כיתות להצגה'));
            card.append(grid);
            area.append(card);
        }
        if (!area.children.length)
            area.append(el('p', grades.length ? 'לא נמצאו תוצאות' : 'יש ליצור שכבה ראשונה'));
    }
    search.oninput = draw;
    content.replaceChildren(metrics, toolbar, area);
    draw();
}
function structureEditor(root, kind, row, grades, preferredGrade) {
    const isGrade = kind === 'grades';
    const form = $('editform'), parent = $('fields');
    parent.replaceChildren();
    $('editError').textContent = '';
    $('editTitle').textContent = `${row ? 'עריכת' : 'הוספת'} ${isGrade ? 'שכבה' : 'כיתה'}`;
    const defaults = { gradeNumber: 1, classNumber: 1, studentCount: 0, active: true, gradeLevelId: preferredGrade };
    const values = row || defaults;
    const specs = isGrade ? [['gradeNumber', 'מספר שכבה', 'number', 0, true], ['name', 'שם שכבה', 'text', 50, true], ['active', 'פעילה', 'bool']] : [['classNumber', 'מספר כיתה', 'number', 0, true], ['name', 'שם כיתה', 'text', 50, true], ['teacherName', 'שם מחנך/ת', 'text', 150], ['studentCount', 'מספר תלמידים', 'number', 0, true], ['active', 'פעילה', 'bool']];
    if (!isGrade) {
        const l = el('label', 'שכבה'), select = el('select');
        select.name = 'gradeLevelId';
        select.required = true;
        for (const g of grades.filter(g => g.active || g.id === row?.gradeLevelId)) {
            const o = el('option', g.name + (g.active ? '' : ' (לא פעילה)'));
            o.value = g.id;
            select.append(o);
        }
        if (values.gradeLevelId != null)
            select.value = String(values.gradeLevelId);
        l.append(select);
        parent.append(l);
    }
    for (const spec of specs) {
        const i = inputField(parent, spec, values[spec[0]]);
        if (['gradeNumber', 'classNumber'].includes(spec[0]))
            i.min = 1;
        if (spec[0] === 'gradeNumber')
            i.max = 12;
    }
    form.onsubmit = async (e) => {
        e.preventDefault();
        const data = {};
        for (const [key, , type] of specs) {
            const v = form.elements[key].value;
            data[key] = type === 'bool' ? v === 'true' : type === 'number' ? Number(v) : v.trim();
        }
        if (!isGrade)
            data.gradeLevelId = Number(form.elements.gradeLevelId.value);
        if (!data.name) {
            $('editError').textContent = 'יש להזין שם';
            return;
        }
        $('save').disabled = true;
        $('close').disabled = true;
        $('editError').textContent = '';
        try {
            await api(`${root}/${kind}${row ? '/' + row.id : ''}`, row ? 'PUT' : 'POST', data);
            $('editor').close();
            form.reset();
            await render();
        }
        catch (error) {
            $('editError').textContent = error.message;
        }
        finally {
            $('save').disabled = false;
            $('close').disabled = false;
        }
    };
    $('editor').showModal();
}
// Stage 10: event management
const eventTypes = { ANNUAL_TRIP: 'טיול שנתי', DAY_TRIP: 'טיול יומי', SOCIAL_ACTIVITY: 'פעילות חברתית', CEREMONY: 'טקס', WORKSHOP: 'סדנה', LECTURE: 'הרצאה', SPORTS_DAY: 'יום ספורט', CULTURAL_EVENT: 'אירוע תרבות', VOLUNTEERING: 'התנדבות', OTHER: 'אחר' };
const eventStatuses = { DRAFT: 'טיוטה', PLANNING: 'בתכנון', PENDING_APPROVAL: 'ממתין לאישור', APPROVED: 'מאושר', IN_PROGRESS: 'בביצוע', COMPLETED: 'הסתיים', CANCELLED: 'מבוטל' };
const canEditEvents = () => ['SCHOOL_ADMIN', 'PRINCIPAL'].includes(me.role);
const eventDate = v => v ? String(v).slice(0, 16).replace('T', ' ') : '—';
const money = v => new Intl.NumberFormat('he-IL', { style: 'currency', currency: 'ILS' }).format(v ?? 0);
async function renderCoordinator() {
    const ticket = ++generation;
    $('message').textContent = '';
    if (view === 'password') {
        passwordForm();
        return;
    }
    $('heading').textContent = 'ניהול טיולים ואירועים';
    content.replaceChildren(el('p', 'טוען נתונים…'));
    try {
        const root = `/api/schools/${me.schoolId}`;
        if (view === 'calendar') await renderCalendar(root, ticket);
        else if (view === 'reports') await renderReports(root, ticket);
        else if (view === 'tasks') await renderTaskCenter(root, ticket);
        else if (view === 'suppliers')
            await renderSuppliers(root, ticket);
        else
            await renderEvents(root, ticket);
    }
    catch (e) {
        if (ticket === generation) {
            content.replaceChildren();
            $('message').textContent = e.message;
        }
    }
}
async function renderEvents(root, ticket) {
    const [events, users] = await Promise.all([api(root + '/events'), api(root + '/users')]);
    if (ticket !== generation)
        return;
    const metrics = el('div', null, 'metrics');
    for (const [name, value] of [['כלל האירועים', events.length], ['בתכנון', events.filter(e => ['DRAFT', 'PLANNING', 'PENDING_APPROVAL'].includes(e.status)).length], ['מאושרים', events.filter(e => e.status === 'APPROVED').length], ['הסתיימו', events.filter(e => e.status === 'COMPLETED').length]]) {
        const m = el('div', name, 'metric');
        m.append(el('strong', value));
        metrics.append(m);
    }
    const toolbar = el('div', null, 'toolbar');
    const search = el('input');
    search.placeholder = 'חיפוש אירוע או יעד';
    search.setAttribute('aria-label', search.placeholder);
    const filter = el('select');
    filter.setAttribute('aria-label', 'סינון סטטוס');
    filter.append(new Option('כל הסטטוסים', ''));
    for (const [k, v] of Object.entries(eventStatuses))
        filter.append(new Option(v, k));
    toolbar.append(search, filter);
    if (canEditEvents())
        toolbar.append(button('אירוע חדש', () => eventEditor(root, null, users)));
    const area = el('div', null, 'event-grid');
    function draw() {
        area.replaceChildren();
        const q = search.value.trim().toLowerCase();
        for (const e of events) {
            if (filter.value && e.status !== filter.value)
                continue;
            if (![e.title, e.destination, eventTypes[e.eventType]].some(v => String(v ?? '').toLowerCase().includes(q)))
                continue;
            const card = el('article', null, 'event-card');
            card.append(el('h2', e.title), el('span', eventStatuses[e.status] || e.status, 'event-status'), el('p', eventTypes[e.eventType] || e.eventType), el('p', `יעד: ${e.destination || '—'}`), el('p', `${eventDate(e.startAt)} – ${eventDate(e.endAt)}`), el('p', `תקציב מאושר: ${money(e.approvedBudget)}`), el('p', `רכז/ת: ${users.find(u => u.id === e.coordinatorId)?.fullName || '—'}`), button('פרטי אירוע', () => eventEditor(root, e, users, !canEditEvents())));
            card.append(button('משתתפים ואוטובוסים', () => renderTrip(root, e)), button('הצעות מחיר', () => renderQuotes(root, e)), button('תקציב ותשלומים', () => renderFinance(root, e)), button('מסמכים', () => renderDocuments(root, e)), button('משימות', () => renderTaskCenter(root, ++generation, e)));
            area.append(card);
        }
        if (!area.children.length)
            area.append(el('p', 'אין אירועים להצגה'));
    }
    search.oninput = draw;
    filter.onchange = draw;
    content.replaceChildren(metrics, toolbar, area);
    draw();
}
function eventEditor(root, row, users, readOnly = false, selectedDate = null, guided = false) {
    const form = $('editform'), parent = $('fields');
    parent.replaceChildren();
    $('editError').textContent = '';
    $('editTitle').textContent = row ? 'פרטי אירוע' : 'אירוע חדש';
    $('save').hidden = readOnly;
    if (guided) $('save').textContent = 'שמירה והמשך';
    const specs = [['title', 'שם האירוע', 'text', 200, true], ['eventType', 'סוג אירוע', eventTypes], ['status', 'סטטוס', eventStatuses], ['destination', 'יעד', 'text', 250], ['startAt', 'תחילת האירוע', 'datetime-local', 0, true], ['endAt', 'סיום האירוע', 'datetime-local', 0, true], ['departureLocation', 'מקום יציאה', 'text', 250], ['returnLocation', 'מקום חזרה', 'text', 250], ['approvedBudget', 'תקציב מאושר ₪', 'number', 0, true], ['description', 'תיאור', 'textarea', 20000], ['itinerary', 'מסלול ותוכנית', 'textarea', 20000], ['notes', 'הערות', 'textarea', 20000]];
    const values = row || { eventType: 'ANNUAL_TRIP', status: 'DRAFT', approvedBudget: 0, startAt: selectedDate ? selectedDate + 'T08:00' : '', endAt: selectedDate ? selectedDate + 'T14:00' : '' };
    for (const [k, title, type, max, required] of specs) {
        let i;
        const l = el('label', title);
        if (typeof type === 'object') {
            i = el('select');
            for (const [v, t] of Object.entries(type))
                i.append(new Option(t, v));
        }
        else if (type === 'textarea') {
            i = el('textarea');
            i.rows = 4;
            i.maxLength = max;
        }
        else {
            i = el('input');
            i.type = type;
            i.required = !!required;
            if (max)
                i.maxLength = max;
            if (type === 'number') {
                i.min = 0;
                i.max = '999999999999.99';
                i.step = '0.01';
            }
        }
        i.name = k;
        i.value = type === 'datetime-local' ? String(values[k] ?? '').slice(0, 16) : values[k] ?? '';
        i.disabled = readOnly;
        l.append(i);
        parent.append(l);
    }
    const l = el('label', 'רכז/ת אחראי/ת'), select = el('select');
    select.name = 'coordinatorId';
    select.append(new Option('ללא שיוך', ''));
    for (const u of users.filter(u => u.enabled || u.id === row?.coordinatorId))
        select.append(new Option(u.fullName, u.id));
    select.value = values.coordinatorId ?? '';
    select.disabled = readOnly;
    l.append(select);
    parent.append(l);
    form.onsubmit = async (e) => { e.preventDefault(); if (readOnly)
        return; const data = {}; for (const [k, , t] of specs) {
        const v = form.elements[k].value;
        data[k] = t === 'number' ? Number(v) : v.trim();
    } data.coordinatorId = select.value ? Number(select.value) : null; if (!data.title || data.endAt <= data.startAt) {
        $('editError').textContent = 'יש להזין שם ומועד סיום אחרי ההתחלה';
        return;
    } $('save').disabled = true; $('close').disabled = true; try {
        const saved = await api(root + '/events' + (row ? '/' + row.id : ''), row ? 'PUT' : 'POST', data);
        $('editor').close();
        if (guided) { planning = {root, event: saved, users}; await planningStep(1); }
        else await render();
    }
    catch (err) {
        $('editError').textContent = err.message;
    }
    finally {
        $('save').disabled = false;
        $('close').disabled = false;
    } };
    $('editor').showModal();
}
$('editor').addEventListener('close', () => { $('save').hidden = false; $('save').textContent = 'שמירה'; });
// Stage 11: participants and transport
const canEditTrip = () => ['SCHOOL_ADMIN', 'PRINCIPAL', 'TRIP_COORDINATOR', 'SOCIAL_COORDINATOR'].includes(me.role);
async function renderTrip(root, event) {
    const ticket = ++generation;
    $('heading').textContent = event.title;
    $('message').textContent = '';
    content.replaceChildren(button('חזרה לאירועים', () => render()), el('p', 'טוען נתונים…'));
    const url = root + '/events/' + event.id;
    try {
        const [participants, buses, classes, grades, suppliers, transport] = await Promise.all([api(url + '/participants'), api(url + '/buses'), api(root + '/classes'), api(root + '/grades'), api(root + '/suppliers'), api(url + '/transport')]);
        if (ticket !== generation)
            return;
        const sum = (rows, key) => rows.reduce((n, r) => n + Number(r[key] ?? 0), 0);
        const metrics = el('div', null, 'metrics');
        for (const [name, value] of [['תלמידים מתוכננים', sum(participants, 'plannedStudents')], ['תלמידים מאושרים', sum(participants, 'confirmedStudents')], ['מלווים', sum(participants, 'teacherCount') + sum(participants, 'parentEscortCount')], ['כלל המשתתפים', transport.totalParticipants], ['אוטובוסים', transport.busCount], ['קיבולת כוללת', transport.totalCapacity], ['קיבולת מאושרת', transport.confirmedCapacity], ['מקומות לא משובצים', transport.availableSeats]]) {
            const m = el('div', name, 'metric');
            m.append(el('strong', value));
            metrics.append(m);
        }
        const warning = el('p', transport.confirmedCapacity < transport.totalParticipants ? `חסרים ${transport.totalParticipants - transport.confirmedCapacity} מקומות באוטובוסים מאושרים` : 'הקיבולת המאושרת מספיקה למשתתפים המאושרים', 'trip-warning');
        const balance = el('p', `משתתפים: ${transport.totalParticipants} | נוסעים ששובצו: ${transport.assignedPassengers} | הפרש: ${transport.totalParticipants - transport.assignedPassengers}`);
        const className = id => classes.find(c => String(c.id) === String(id))?.name ?? String(id);
        const eligible = classes.filter(c => c.active && grades.some(g => String(g.id) === String(c.gradeLevelId) && g.active));
        const pt = el('div', null, 'toolbar');
        pt.append(el('h2', 'כיתות משתתפות'));
        if (canEditTrip()) {
            const add = button('שיוך כיתה', () => tripEditor(root, event, 'participants', null, eligible.filter(c => !participants.some(p => String(p.classRoomId) === String(c.id))), suppliers));
            add.disabled = !eligible.some(c => !participants.some(p => String(p.classRoomId) === String(c.id)));
            pt.append(add);
        }
        const wrap = el('div', null, 'tablewrap'), tableNode = el('table'), head = el('thead'), hr = el('tr');
        for (const h of ['כיתה', 'מתוכננים', 'מאושרים', 'מורים', 'הורים', 'סה״כ', 'פעולות'])
            hr.append(el('th', h));
        head.append(hr);
        tableNode.append(head);
        const body = el('tbody');
        for (const p of participants) {
            const tr = el('tr');
            for (const v of [className(p.classRoomId), p.plannedStudents, p.confirmedStudents, p.teacherCount, p.parentEscortCount, p.totalParticipants])
                tr.append(el('td', v));
            const td = el('td');
            if (canEditTrip())
                td.append(button('עריכה', () => tripEditor(root, event, 'participants', p, classes.filter(c => String(c.id) === String(p.classRoomId) || (eligible.includes(c) && !participants.some(x => String(x.classRoomId) === String(c.id)))), suppliers)));
            tr.append(td);
            body.append(tr);
        }
        tableNode.append(body);
        wrap.append(tableNode);
        if (!participants.length)
            wrap.append(el('p', 'טרם שויכו כיתות'));
        const bt = el('div', null, 'toolbar');
        bt.append(el('h2', 'מערך אוטובוסים'));
        if (canEditTrip())
            bt.append(button('הוספת אוטובוס', () => tripEditor(root, event, 'buses', null, classes, suppliers, Math.max(0, ...buses.map(b => b.busNumber)) + 1)));
        const grid = el('div', null, 'event-grid');
        for (const b of buses) {
            const card = el('article', null, 'event-card');
            const bar = el('progress');
            bar.max = b.capacity;
            bar.value = b.assignedPassengers;
            card.append(el('h3', 'אוטובוס ' + b.busNumber), el('p', b.confirmed ? 'מאושר' : 'טרם אושר'), el('p', `תפוסה: ${b.assignedPassengers}/${b.capacity}`), bar, el('p', `מקומות פנויים: ${b.availableSeats}`), el('p', `נהג: ${b.driverName || '—'} | ${b.driverPhone || '—'}`), el('p', `רכב: ${b.vehicleNumber || '—'}`), el('p', `מורה אחראי: ${b.responsibleTeacher || '—'}`), el('p', `ספק: ${suppliers.find(s => String(s.id) === String(b.supplierId))?.companyName || '—'}`));
            if (canEditTrip())
                card.append(button('עריכה', () => tripEditor(root, event, 'buses', b, classes, suppliers)));
            grid.append(card);
        }
        if (!buses.length)
            grid.append(el('p', 'טרם נוספו אוטובוסים'));
        content.replaceChildren(button('חזרה לאירועים', () => render()), metrics, warning, balance, pt, wrap, bt, grid);
        planningNav(root, event, 1);
    }
    catch (err) {
        if (ticket === generation) {
            $('message').textContent = err.message;
            content.replaceChildren(button('חזרה לאירועים', () => render()));
        }
    }
}
function tripEditor(root, event, kind, row, classes, suppliers, nextBus = 1) {
    const participant = kind === 'participants', form = $('editform'), parent = $('fields');
    parent.replaceChildren();
    $('editError').textContent = '';
    $('save').hidden = false;
    $('editTitle').textContent = (row ? 'עריכת ' : 'הוספת ') + (participant ? 'כיתה משתתפת' : 'אוטובוס');
    const values = row || { plannedStudents: classes[0]?.studentCount ?? 0, confirmedStudents: 0, teacherCount: 0, parentEscortCount: 0, busNumber: nextBus, capacity: 55, assignedPassengers: 0, confirmed: false };
    function selectField(key, title, options, optional) { const l = el('label', title), i = el('select'); i.name = key; i.required = !optional; if (optional)
        i.append(new Option('ללא שיוך', '')); for (const [id, name] of options)
        i.append(new Option(name, id)); if (values[key] != null)
        i.value = String(values[key]); l.append(i); parent.append(l); return i; }
    const specs = participant ? [['plannedStudents', 'תלמידים מתוכננים', 'number', 0, true], ['confirmedStudents', 'תלמידים מאושרים', 'number', 0, true], ['teacherCount', 'מורים מלווים', 'number', 0, true], ['parentEscortCount', 'הורים מלווים', 'number', 0, true], ['notes', 'הערות', 'text', 1000]] : [['busNumber', 'מספר אוטובוס', 'number', 0, true], ['vehicleNumber', 'מספר רכב', 'text', 30], ['capacity', 'קיבולת', 'number', 0, true], ['assignedPassengers', 'נוסעים משובצים', 'number', 0, true], ['driverName', 'שם נהג', 'text', 150], ['driverPhone', 'טלפון נהג', 'tel', 30], ['responsibleTeacher', 'מורה אחראי', 'text', 150], ['departureAt', 'יציאה', 'datetime-local'], ['returnAt', 'חזרה', 'datetime-local'], ['pickupLocation', 'מקום איסוף', 'text', 250], ['confirmed', 'מאושר', 'bool'], ['notes', 'הערות', 'text', 1000]];
    const select = participant ? selectField('classRoomId', 'כיתה', classes.map(c => [c.id, c.name]), false) : selectField('supplierId', 'ספק הסעות', suppliers.filter(s => (s.active && s.supplierType === 'TRANSPORTATION') || String(s.id) === String(row?.supplierId)).map(s => [s.id, s.companyName]), true);
    for (const spec of specs) {
        const [key, , type] = spec;
        const i = inputField(parent, spec, type === 'datetime-local' ? null : values[key]);
        if (type === 'datetime-local')
            i.value = String(values[key] ?? '').slice(0, 16);
        if (['capacity', 'busNumber'].includes(key))
            i.min = 1;
    }
    if (participant && !row)
        select.onchange = () => { form.elements.plannedStudents.value = classes.find(c => String(c.id) === select.value)?.studentCount ?? 0; };
    form.onsubmit = async (e) => {
        e.preventDefault();
        const data = {};
        for (const [k, , t] of specs) {
            const v = form.elements[k].value;
            data[k] = t === 'number' ? Number(v) : t === 'bool' ? v === 'true' : t === 'datetime-local' ? (v || null) : v.trim();
        }
        data[select.name] = select.value ? Number(select.value) : null;
        if (participant && data.confirmedStudents > data.plannedStudents) {
            $('editError').textContent = 'מספר המאושרים חורג מהמתוכננים';
            return;
        }
        if (!participant && (data.assignedPassengers > data.capacity || (data.departureAt && data.returnAt && data.returnAt <= data.departureAt))) {
            $('editError').textContent = 'יש לבדוק קיבולת ומועדי יציאה וחזרה';
            return;
        }
        $('save').disabled = true;
        $('close').disabled = true;
        $('editError').textContent = '';
        try {
            await api(row ? root + '/' + kind + '/' + row.id : root + '/events/' + event.id + '/' + kind, row ? 'PUT' : 'POST', data);
            $('editor').close();
            await renderTrip(root, event);
        }
        catch (err) {
            $('editError').textContent = err.message;
        }
        finally {
            $('save').disabled = false;
            $('close').disabled = false;
        }
    };
    $('editor').showModal();
}
// Stage 12: procurement. Existing server-side write permissions are preserved.
const supplierTypes = { TRANSPORTATION: 'הסעות', TOUR_GUIDE: 'הדרכה', SECURITY: 'אבטחה', MEDICAL: 'רפואה', FOOD: 'מזון', ACCOMMODATION: 'לינה', ATTRACTION: 'אטרקציות', LECTURER: 'הרצאות', ENTERTAINMENT: 'בידור', EQUIPMENT: 'ציוד', OTHER: 'אחר' };
const quoteStatuses = { RECEIVED: 'התקבלה', UNDER_REVIEW: 'בבדיקה', APPROVED: 'מאושרת', REJECTED: 'נדחתה', CANCELLED: 'מבוטלת' };
const canProcure = () => ['SCHOOL_ADMIN', 'PRINCIPAL', 'SECRETARY'].includes(me.role);
const today = () => { const d = new Date(); return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10); };
const expired = q => !!q.validUntil && q.validUntil < today();
const supplierSpecs = [['companyName', 'שם ספק', 'text', 200, true], ['supplierType', 'תחום פעילות', supplierTypes], ['businessNumber', 'מספר עוסק / ח״פ', 'text', 30], ['contactName', 'איש קשר', 'text', 150], ['phone', 'טלפון', 'tel', 30], ['email', 'דוא״ל', 'email', 150], ['address', 'כתובת', 'text', 250], ['website', 'אתר אינטרנט', 'text', 300], ['active', 'פעיל', 'bool'], ['notes', 'הערות', 'textarea', 20000]];
function procurementTable(rows, cols, onEdit) {
    const wrap = el('div', null, 'tablewrap'), t = el('table'), h = el('thead'), hr = el('tr');
    for (const [, title] of cols)
        hr.append(el('th', title));
    if (onEdit)
        hr.append(el('th', 'פעולות'));
    h.append(hr);
    t.append(h);
    const b = el('tbody');
    for (const row of rows) {
        const tr = el('tr');
        for (const [key, , fmt] of cols)
            tr.append(el('td', fmt ? fmt(row[key], row) : String(row[key] ?? '—')));
        if (onEdit) {
            const td = el('td');
            td.append(button('עריכה', () => onEdit(row)));
            tr.append(td);
        }
        b.append(tr);
    }
    t.append(b);
    wrap.append(t);
    if (!rows.length)
        wrap.append(el('p', 'אין רשומות להצגה'));
    return wrap;
}
function procurementEditor(title, specs, values, url, method, refresh, validate) {
    const form = $('editform'), parent = $('fields');
    parent.replaceChildren();
    $('editTitle').textContent = title;
    $('editError').textContent = '';
    $('save').hidden = false;
    for (const [key, name, type, max, required] of specs) {
        const l = el('label', name);
        let i;
        if (typeof type === 'object' || type === 'bool') {
            i = el('select');
            const options = type === 'bool' ? { 'true': 'כן', 'false': 'לא' } : type;
            for (const [v, t] of Object.entries(options))
                i.append(new Option(t, v));
            i.required = true;
        }
        else if (type === 'textarea') {
            i = el('textarea');
            i.rows = 4;
            i.maxLength = max;
        }
        else {
            i = el('input');
            i.type = type;
            i.required = !!required;
            if (max)
                i.maxLength = max;
            if (type === 'number') {
                i.min = 0;
                i.step = '0.01';
                i.max = key === 'vatRate' ? 100 : '999999999999.99';
            }
        }
        i.name = key;
        if (values[key] != null)
            i.value = String(values[key]);
        l.append(i);
        parent.append(l);
    }
    if (form.elements.amountBeforeVat) {
        const preview = el('p', null, 'quote-preview');
        parent.append(preview);
        const update = () => { const a = Number(form.elements.amountBeforeVat.value), v = Number(form.elements.vatRate.value); preview.textContent = 'סה״כ משוער כולל מע״מ: ' + money(a + a * v / 100); };
        form.elements.amountBeforeVat.oninput = update;
        form.elements.vatRate.oninput = update;
        update();
    }
    form.onsubmit = async (e) => {
        e.preventDefault();
        const data = {};
        for (const [k, , t] of specs) {
            const v = form.elements[k].value;
            data[k] = t === 'bool' ? v === 'true' : t === 'number' ? v : t === 'date' ? (v || null) : v.trim();
        }
        for (const key of ['supplierId', 'quoteId'])
            if (key in data)
                data[key] = data[key] ? Number(data[key]) : null;
        const error = validate?.(data);
        if (error) {
            $('editError').textContent = error;
            return;
        }
        $('save').disabled = true;
        $('close').disabled = true;
        $('editError').textContent = '';
        try {
            await api(url, method, data);
            $('editor').close();
            await refresh();
        }
        catch (err) {
            $('editError').textContent = err.message;
        }
        finally {
            $('save').disabled = false;
            $('close').disabled = false;
        }
    };
    $('editor').showModal();
}
async function renderSuppliers(root, ticket = ++generation) {
    $('heading').textContent = 'ניהול ספקים';
    $('message').textContent = '';
    content.replaceChildren(el('p', 'טוען נתונים…'));
    try {
        const rows = await api(root + '/suppliers');
        if (ticket !== generation)
            return;
        const edit = row => procurementEditor(row ? 'עריכת ספק' : 'ספק חדש', supplierSpecs, row || { active: true, supplierType: 'TRANSPORTATION' }, root + '/suppliers' + (row ? '/' + row.id : ''), row ? 'PUT' : 'POST', () => renderSuppliers(root), d => !d.companyName ? 'יש להזין שם ספק' : null);
        const toolbar = el('div', null, 'toolbar'), search = el('input'), filter = el('select'), area = el('div');
        search.placeholder = 'חיפוש ספק';
        search.setAttribute('aria-label', 'חיפוש ספק');
        filter.setAttribute('aria-label', 'תחום פעילות');
        filter.append(new Option('כל התחומים', ''));
        for (const [k, v] of Object.entries(supplierTypes))
            filter.append(new Option(v, k));
        toolbar.append(search, filter);
        if (canProcure())
            toolbar.append(button('הוספת ספק', () => edit(null)));
        const draw = () => area.replaceChildren(procurementTable(rows.filter(r => (!filter.value || r.supplierType === filter.value) && [r.companyName, r.businessNumber, r.contactName, r.phone].some(v => String(v ?? '').toLowerCase().includes(search.value.trim().toLowerCase()))), [['companyName', 'שם ספק'], ['supplierType', 'תחום', v => supplierTypes[v] || v], ['businessNumber', 'ח״פ / עוסק'], ['contactName', 'איש קשר'], ['phone', 'טלפון'], ['active', 'פעיל', yes]], canProcure() ? edit : null));
        search.oninput = draw;
        filter.onchange = draw;
        content.replaceChildren(toolbar, el('p', `ספקים: ${rows.length} | פעילים: ${rows.filter(r => r.active).length}`), area);
        draw();
    }
    catch (e) {
        if (ticket === generation) {
            content.replaceChildren();
            $('message').textContent = e.message;
        }
    }
}
async function renderQuotes(root, event) {
    const ticket = ++generation, url = root + '/events/' + event.id + '/quotes';
    $('heading').textContent = 'הצעות מחיר – ' + event.title;
    $('message').textContent = '';
    content.replaceChildren(button('חזרה לאירועים', () => render()), el('p', 'טוען נתונים…'));
    try {
        const [rows, suppliers] = await Promise.all([api(url), api(root + '/suppliers')]);
        if (ticket !== generation)
            return;
        const supplier = id => suppliers.find(s => String(s.id) === String(id));
        const edit = row => { const options = Object.fromEntries(suppliers.filter(s => s.active || String(s.id) === String(row?.supplierId)).map(s => [s.id, s.companyName])); const specs = [['supplierId', 'ספק', options], ['title', 'כותרת הצעה', 'text', 200, true], ['quoteNumber', 'מספר הצעה', 'text', 100], ['quoteDate', 'תאריך הצעה', 'date', 0, true], ['validUntil', 'בתוקף עד', 'date'], ['amountBeforeVat', 'מחיר לפני מע״מ', 'number', 0, true], ['vatRate', 'שיעור מע״מ (%)', 'number', 0, true], ['status', 'סטטוס', quoteStatuses], ['description', 'תכולת ההצעה', 'textarea', 20000], ['notes', 'הערות', 'textarea', 20000]]; procurementEditor(row ? 'עריכת הצעה' : 'הצעה חדשה', specs, row || { quoteDate: today(), amountBeforeVat: 0, vatRate: 0, status: 'RECEIVED' }, row ? root + '/quotes/' + row.id : url, row ? 'PUT' : 'POST', () => renderQuotes(root, event), d => !d.title || !d.supplierId ? 'יש לבחור ספק ולהזין כותרת' : d.validUntil && d.validUntil < d.quoteDate ? 'תאריך התוקף אינו תקין' : null); };
        const toolbar = el('div', null, 'toolbar');
        toolbar.append(button('חזרה לאירועים', () => render()));
        if (canProcure()) {
            const add = button('הצעת מחיר חדשה', () => edit(null));
            add.disabled = !suppliers.some(s => s.active);
            toolbar.append(add);
        }
        const filter = el('select');
        filter.setAttribute('aria-label', 'תחום להשוואה');
        filter.append(new Option('כל התחומים', ''));
        for (const [k, v] of Object.entries(supplierTypes))
            filter.append(new Option(v, k));
        toolbar.append(filter);
        const area = el('div');
        const draw = () => { const filtered = rows.filter(q => !filter.value || supplier(q.supplierId)?.supplierType === filter.value).sort((a, b) => Number(a.totalAmount) - Number(b.totalAmount)); const eligible = filtered.filter(q => !expired(q) && !['REJECTED', 'CANCELLED'].includes(q.status)); const comparison = el('section', null, 'panel quote-comparison'); comparison.append(el('h2', 'השוואת מחירים כולל מע״מ'), el('p', 'יש להשוות רק הצעות בעלות תכולה זהה. הצעות שנדחו, בוטלו או פג תוקפן אינן נכללות בהשוואה.')); if (!filter.value)
            comparison.append(el('p', 'בחר תחום פעילות כדי להציג השוואה.'));
        else if (!eligible.length)
            comparison.append(el('p', 'אין הצעות מתאימות להשוואה'));
        else {
            const max = Math.max(1, ...eligible.map(q => Number(q.totalAmount)));
            for (const q of eligible) {
                const line = el('div', null, 'quote-line');
                const bar = el('progress');
                bar.max = max;
                bar.value = Number(q.totalAmount);
                line.append(el('strong', `${supplier(q.supplierId)?.companyName || 'ספק'} – ${q.title}`), el('p', money(q.totalAmount)), bar);
                comparison.append(line);
            }
            comparison.append(el('p', 'פער מחירים: ' + money(Number(eligible.at(-1).totalAmount) - Number(eligible[0].totalAmount))));
        } area.replaceChildren(procurementTable(filtered, [['title', 'הצעה'], ['supplierId', 'ספק', v => supplier(v)?.companyName || '—'], ['amountBeforeVat', 'לפני מע״מ', money], ['vatAmount', 'מע״מ', money], ['totalAmount', 'כולל מע״מ', money], ['validUntil', 'תוקף', (v, q) => (v || 'ללא תאריך') + (expired(q) ? ' (פג תוקף)' : '')], ['status', 'סטטוס', v => quoteStatuses[v] || v]], canProcure() ? edit : null), comparison); };
        filter.onchange = draw;
        content.replaceChildren(toolbar, el('p', `הצעות: ${rows.length} | מאושרות: ${rows.filter(q => q.status === 'APPROVED').length}`), area);
        if (!suppliers.some(s => s.active))
            content.insertBefore(el('p', 'יש להוסיף ספק פעיל במאגר הספקים.'), area);
        draw();
        planningNav(root, event, 2);
    }
    catch (e) {
        if (ticket === generation) {
            $('message').textContent = e.message;
            content.replaceChildren(button('חזרה לאירועים', () => render()));
        }
    }
}
const paymentMethods = { BANK_TRANSFER: 'העברה בנקאית', CREDIT_CARD: 'כרטיס אשראי', CHECK: 'המחאה', CASH: 'מזומן', OTHER: 'אחר' };
const financeApprove = () => ['SCHOOL_ADMIN', 'PRINCIPAL'].includes(me.role);
const cents = v => Math.round(Number(v) * 100);
async function financeAction(url, caption, refresh, b) { if (!confirm(caption))
    return; b.disabled = true; try {
    await api(url, 'POST');
    await refresh();
}
catch (e) {
    $('message').textContent = e.message;
}
finally {
    b.disabled = false;
} }
async function renderFinance(root, event) {
    const ticket = ++generation, base = root + '/events/' + event.id, refresh = () => renderFinance(root, event);
    $('heading').textContent = 'כספים – ' + event.title;
    $('message').textContent = '';
    content.replaceChildren(button('חזרה לאירועים', () => render()), el('p', 'טוען נתונים…'));
    try {
        const [budget, expenses, suppliers, quotes] = await Promise.all([api(base + '/budget'), api(base + '/expenses'), api(root + '/suppliers'), api(base + '/quotes')]);
        const histories = await Promise.all(expenses.map(e => api(root + '/expenses/' + e.id + '/payments')));
        if (ticket !== generation)
            return;
        const supplier = id => suppliers.find(s => String(s.id) === String(id));
        const editExpense = (row, quote) => {
            const values = row || { title: quote?.title || '', supplierId: quote?.supplierId, quoteId: quote?.id, totalAmount: quote?.totalAmount ?? 0, expenseDate: today() };
            const supplierOptions = { '': 'ללא ספק', ...Object.fromEntries(suppliers.filter(s => s.active || String(s.id) === String(values.supplierId)).map(s => [s.id, s.companyName])) };
            const quoteOptions = { '': 'ללא הצעה', ...Object.fromEntries(quotes.filter(q => (q.status === 'APPROVED' && !expired(q) && !expenses.some(e => String(e.quoteId) === String(q.id))) || String(q.id) === String(values.quoteId)).map(q => [q.id, q.title + ' – ' + money(q.totalAmount)])) };
            const specs = [['title', 'כותרת הוצאה', 'text', 200, true], ['supplierId', 'ספק', supplierOptions], ['quoteId', 'הצעת מחיר', quoteOptions], ['totalAmount', 'סכום כולל מע״מ', 'number', 0, true], ['expenseDate', 'תאריך הוצאה', 'date', 0, true], ['dueDate', 'מועד לתשלום', 'date'], ['invoiceNumber', 'מספר חשבונית', 'text', 100], ['notes', 'הערות', 'textarea', 20000]];
            procurementEditor(row ? 'עריכת הוצאה' : 'הוצאה חדשה', specs, values, row ? root + '/expenses/' + row.id : base + '/expenses', row ? 'PUT' : 'POST', refresh, d => { if (!d.title)
                return 'יש להזין כותרת'; if (d.quoteId) {
                const q = quotes.find(q => String(q.id) === String(d.quoteId));
                if (!q || String(q.supplierId) !== String(d.supplierId))
                    return 'יש לבחור את הספק של ההצעה';
            } return null; });
            const form = $('editform');
            form.elements.quoteId.onchange = () => { const q = quotes.find(q => String(q.id) === form.elements.quoteId.value); if (q) {
                form.elements.supplierId.value = String(q.supplierId);
                form.elements.title.value = q.title;
                form.elements.totalAmount.value = q.totalAmount;
            } };
        };
        const editPayment = (expense, row, paid) => { const max = cents(expense.totalAmount) - paid + (row ? cents(row.amount) : 0); procurementEditor(row ? 'עריכת תשלום' : 'רישום תשלום', [['amount', 'סכום תשלום', 'number', 0, true], ['paymentDate', 'תאריך תשלום', 'date', 0, true], ['paymentMethod', 'אמצעי תשלום', paymentMethods], ['referenceNumber', 'אסמכתה', 'text', 100], ['receiptNumber', 'מספר קבלה', 'text', 100], ['notes', 'הערות', 'textarea', 20000]], row || { amount: (max / 100).toFixed(2), paymentDate: today(), paymentMethod: 'BANK_TRANSFER' }, row ? root + '/payments/' + row.id : root + '/expenses/' + expense.id + '/payments', row ? 'PUT' : 'POST', refresh, d => cents(d.amount) <= 0 || cents(d.amount) > max ? 'סכום התשלום חייב להיות חיובי ולא לחרוג מהיתרה' : null); };
        const toolbar = el('div', null, 'toolbar');
        toolbar.append(button('חזרה לאירועים', () => render()));
        if (canProcure()) {
            toolbar.append(button('הוצאה חדשה', () => editExpense(null)));
            const select = el('select');
            select.setAttribute('aria-label', 'הצעה מאושרת ליצירת הוצאה');
            select.append(new Option('בחירת הצעה מאושרת', ''));
            for (const q of quotes.filter(q => q.status === 'APPROVED' && !expired(q) && !expenses.some(e => String(e.quoteId) === String(q.id))))
                select.append(new Option(q.title + ' – ' + money(q.totalAmount), q.id));
            const add = button('יצירת הוצאה מהצעה', () => { const q = quotes.find(q => String(q.id) === select.value); if (q)
                editExpense(null, q); });
            add.disabled = true;
            select.onchange = () => add.disabled = !select.value;
            toolbar.append(select, add);
        }
        const metrics = el('div', null, 'metrics');
        for (const [name, value] of [['תקציב מאושר', budget.approvedBudget], ['הוצאות מאושרות', budget.approvedExpenses], ['שולם', budget.paidAmount], ['יתרה לתשלום', budget.remainingToPay], ['תקציב פנוי', budget.availableBudget]]) {
            const m = el('div', name, 'metric');
            m.append(el('strong', money(value)));
            metrics.append(m);
        }
        const usage = el('section', null, 'panel finance-panel'), bar = el('progress');
        const limit = Number(budget.approvedBudget), used = Number(budget.approvedExpenses);
        bar.max = Math.max(1, limit, used);
        bar.value = used;
        usage.append(el('h2', 'ניצול תקציב'), el('p', limit > 0 ? (used / limit * 100).toFixed(1) + '%' : used > 0 ? 'אין תקציב מאושר' : 'טרם הוגדר תקציב'), bar);
        if (Number(budget.availableBudget) < 0)
            usage.append(el('p', 'חריגה מהתקציב', 'finance-warning'));
        const area = el('div', null, 'finance-grid');
        expenses.forEach((e, i) => {
            const payments = histories[i], paid = payments.filter(p => !p.cancelled).reduce((sum, p) => sum + cents(p.amount), 0), balance = cents(e.totalAmount) - paid;
            const card = el('article', null, 'event-card finance-panel');
            card.append(el('h2', e.title), el('p', supplier(e.supplierId)?.companyName || 'ללא ספק'), el('p', e.cancelled ? 'מבוטלת' : e.approved ? 'מאושרת' : 'ממתינה לאישור'), el('p', 'עלות: ' + money(e.totalAmount) + ' | שולם: ' + money(paid / 100) + ' | יתרה: ' + money(balance / 100)), el('p', 'מועד לתשלום: ' + (e.dueDate || 'לא נקבע') + ' | חשבונית: ' + (e.invoiceNumber || '—')));
            if (e.approved && !e.cancelled && balance > 0 && e.dueDate && e.dueDate < today())
                card.append(el('p', 'מועד התשלום עבר', 'finance-warning'));
            const actions = el('div', null, 'toolbar');
            const action = (name, url, question) => { const b = button(name, () => financeAction(url, question, refresh, b)); actions.append(b); };
            if (!e.cancelled) {
                if (canProcure() && !e.approved)
                    actions.append(button('עריכת הוצאה', () => editExpense(e)));
                if (financeApprove() && !e.approved)
                    action('אישור הוצאה', root + '/expenses/' + e.id + '/approve', 'לאשר את ההוצאה?');
                if (financeApprove() && paid === 0)
                    action('ביטול הוצאה', root + '/expenses/' + e.id + '/cancel', 'לבטל את ההוצאה?');
                if (canProcure() && e.approved && balance > 0)
                    actions.append(button('רישום תשלום', () => editPayment(e, null, paid)));
            }
            card.append(actions, el('h3', 'היסטוריית תשלומים'));
            for (const p of payments) {
                const line = el('div', null, 'finance-payment');
                line.append(el('p', money(p.amount) + ' | ' + p.paymentDate + ' | ' + (paymentMethods[p.paymentMethod] || p.paymentMethod) + (p.cancelled ? ' | מבוטל' : '')), el('p', 'אסמכתה: ' + (p.referenceNumber || '—') + ' | קבלה: ' + (p.receiptNumber || '—')));
                if (!p.cancelled && !e.cancelled) {
                    if (canProcure())
                        line.append(button('עריכת תשלום', () => editPayment(e, p, paid)));
                    if (financeApprove()) {
                        const b = button('ביטול תשלום', () => financeAction(root + '/payments/' + p.id + '/cancel', 'לבטל את רישום התשלום?', refresh, b));
                        line.append(b);
                    }
                }
                card.append(line);
            }
            if (!payments.length)
                card.append(el('p', 'אין תשלומים'));
            area.append(card);
        });
        if (!expenses.length)
            area.append(el('p', 'אין הוצאות להצגה'));
        content.replaceChildren(toolbar, metrics, usage, area);
        planningNav(root, event, 3);
    }
    catch (e) {
        if (ticket === generation) {
            $('message').textContent = e.message;
            content.replaceChildren(button('חזרה לאירועים', () => render()));
        }
    }
}
const documentTypes = { PRICE_QUOTE: 'הצעת מחיר', INVOICE: 'חשבונית', RECEIPT: 'קבלה', PURCHASE_ORDER: 'הזמנת רכש', PARENT_APPROVAL: 'אישור הורים', SAFETY_APPROVAL: 'אישור בטיחות', INSURANCE: 'ביטוח', CONTRACT: 'חוזה', TRIP_PLAN: 'תוכנית טיול', OTHER: 'אחר' };
async function renderDocuments(root, event) {
    const ticket = ++generation, url = root + '/events/' + event.id + '/documents', refresh = () => renderDocuments(root, event);
    $('heading').textContent = 'מסמכים – ' + event.title;
    $('message').textContent = '';
    content.replaceChildren(el('p', 'טוען…'));
    try {
        const [docs, quotes, expenses] = await Promise.all([api(url), api(root + '/events/' + event.id + '/quotes'), api(root + '/events/' + event.id + '/expenses')]);
        const histories = await Promise.all(expenses.map(e => api(root + '/expenses/' + e.id + '/payments')));
        if (ticket !== generation)
            return;
        const toolbar = el('div', null, 'toolbar');
        toolbar.append(button('חזרה לאירועים', () => render()));
        const writable = ['SCHOOL_ADMIN', 'PRINCIPAL', 'SECRETARY', 'TRIP_COORDINATOR', 'SOCIAL_COORDINATOR'].includes(me.role);
        const search = el('input');
        search.placeholder = 'חיפוש מסמך';
        search.setAttribute('aria-label', 'חיפוש מסמך');
        const filter = el('select');
        filter.setAttribute('aria-label', 'סוג מסמך');
        filter.append(new Option('כל הסוגים', ''));
        for (const [k, v] of Object.entries(documentTypes))
            filter.append(new Option(v, k));
        toolbar.append(search, filter);
        const area = el('div', null, 'event-grid');
        const draw = () => {
            area.replaceChildren();
            for (const d of docs.filter(d => (!filter.value || d.documentType === filter.value) && [d.title, d.originalFileName, d.notes].some(v => String(v ?? '').toLowerCase().includes(search.value.toLowerCase())))) {
                const card = el('article', null, 'event-card');
                card.append(el('h3', d.title), el('p', documentTypes[d.documentType] || d.documentType), el('p', d.originalFileName), el('p', Math.ceil(d.fileSize / 1024) + ' KB | ' + date(d.createdAt)), el('p', 'מעלה: ' + (d.uploadedById ?? 'מנהל מערכת')), el('p', d.notes || ''));
                const link = el('a', 'הורדת קובץ');
                link.href = root + '/documents/' + encodeURIComponent(d.id) + '/download';
                card.append(link);
                if (writable)
                    card.append(button('עריכת פרטים', () => procurementEditor('עריכת מסמך', [['title', 'כותרת', 'text', 200, true], ['documentType', 'סוג', documentTypes], ['notes', 'הערות', 'textarea', 1000]], d, root + '/documents/' + d.id, 'PUT', refresh, x => !x.title ? 'יש להזין כותרת' : null)));
                area.append(card);
            }
            if (!area.children.length)
                area.append(el('p', 'אין מסמכים להצגה'));
        };
        search.oninput = draw;
        filter.onchange = draw;
        content.replaceChildren(toolbar);
        if (writable) {
            const form = el('form', null, 'panel document-upload');
            form.append(el('h2', 'העלאת מסמך'));
            const title = inputField(form, ['title', 'כותרת', 'text', 200, true]);
            const notes = inputField(form, ['notes', 'הערות', 'text', 1000]);
            const select = (label, options) => { const l = el('label', label), s = el('select'); for (const [k, v] of options)
                s.append(new Option(v, k)); l.append(s); form.append(l); return s; };
            const type = select('סוג מסמך', Object.entries(documentTypes));
            const relation = select('שיוך למסמך', [['', 'אירוע בלבד'], ...quotes.map(q => ['quote:' + q.id, 'הצעה: ' + q.title]), ...expenses.map(e => ['expense:' + e.id, 'הוצאה: ' + e.title]), ...histories.flatMap((ps, i) => ps.map(p => ['payment:' + p.id, 'תשלום: ' + expenses[i].title + ' – ' + money(p.amount)]))]);
            const file = inputField(form, ['file', 'קובץ PDF / JPG / PNG', 'file', 0, true]);
            file.accept = '.pdf,.jpg,.jpeg,.png';
            const submit = el('button', 'העלאה');
            submit.type = 'submit';
            form.append(submit);
            form.onsubmit = async (e) => { e.preventDefault(); const f = file.files[0]; if (!f || f.size > 20 * 1024 * 1024 || !title.value.trim()) {
                $('message').textContent = 'יש לבחור קובץ עד 20MB ולהזין כותרת';
                return;
            } submit.disabled = true; try {
                const metadata = { title: title.value.trim(), notes: notes.value, documentType: type.value, quoteId: null, expenseId: null, paymentId: null };
                if (relation.value) {
                    const [kind, id] = relation.value.split(':');
                    metadata[kind + 'Id'] = Number(id);
                }
                const body = new FormData();
                body.append('metadata', new Blob([JSON.stringify(metadata)], { type: 'application/json' }));
                body.append('file', f);
                const c = await csrf();
                const r = await fetch(url, { method: 'POST', headers: { [c.headerName]: c.token }, body });
                if (r.status === 401) {
                    location.replace('/login.html');
                    return;
                }
                if (!r.ok) {
                    const error = await r.json().catch(() => null);
                    throw Error(error?.message || 'העלאה נכשלה (' + r.status + ')');
                }
                if (ticket === generation)
                    await refresh();
            }
            catch (err) {
                if (ticket === generation)
                    $('message').textContent = err.message;
            }
            finally {
                submit.disabled = false;
            } };
            content.append(form);
        }
        content.append(area);
        draw();
        planningNav(root, event, 4);
    }
    catch (e) {
        if (ticket === generation) {
            $('message').textContent = e.message;
            content.replaceChildren(button('חזרה לאירועים', () => render()));
        }
    }
}
// Stage 15: calendar and tasks, using existing school-scoped APIs.
const taskStatuses = {PENDING:'ממתינה', IN_PROGRESS:'בביצוע', COMPLETED:'הושלמה', CANCELLED:'מבוטלת'};
const taskPriorities = {LOW:'נמוכה', MEDIUM:'בינונית', HIGH:'גבוהה', URGENT:'דחופה'};
const openTask = t => ['PENDING','IN_PROGRESS'].includes(t.status);
const localNow = () => localDate(new Date());
const calendarKey = d => `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
let calendarMonth = new Date();
async function renderCalendar(root, ticket) {
    $('heading').textContent = 'לוח שנה';
    const [events, users] = await Promise.all([api(root+'/events'), api(root+'/users')]);
    if (ticket !== generation) return;
    const toolbar = el('div',null,'toolbar'), heading = el('h2'), grid = el('div',null,'calendar-grid');
    const filter = el('select'); filter.setAttribute('aria-label','סוג אירוע');
    filter.append(new Option('כל סוגי האירועים',''));
    for (const [key,name] of Object.entries(eventTypes)) filter.append(new Option(name,key));
    const shift = n => { calendarMonth = new Date(calendarMonth.getFullYear(),calendarMonth.getMonth()+n,1); draw(); };
    toolbar.append(button('חודש קודם',()=>shift(-1)),heading,button('חודש הבא',()=>shift(1)),button('היום',()=>{calendarMonth=new Date();draw();}),filter);
    function draw() {
        grid.replaceChildren();
        const y=calendarMonth.getFullYear(), m=calendarMonth.getMonth(), first=new Date(y,m,1), count=new Date(y,m+1,0).getDate();
        heading.textContent=first.toLocaleDateString('he-IL',{month:'long',year:'numeric'});
        for(const day of ['א׳','ב׳','ג׳','ד׳','ה׳','ו׳','ש׳']) grid.append(el('div',day,'calendar-weekday'));
        for(let i=0;i<first.getDay();i++) grid.append(el('div',null,'calendar-empty'));
        for(let i=1;i<=count;i++) {
            const key=calendarKey(new Date(y,m,i)), cell=el('div',null,'calendar-day');
            if(key===today()) cell.classList.add('calendar-today');
            if (canEditEvents()) {
                const open = () => eventEditor(root, null, users, false, key, true);
                const add = button(i + '  +', open);
                add.className = 'calendar-add';
                add.setAttribute('aria-label', 'הוספת אירוע בתאריך ' + key);
                cell.classList.add('calendar-clickable');
                cell.append(add);
                cell.addEventListener('click', e => {
                    if (!e.target.closest('button')) open();
                });
            } else {
                cell.append(el('strong', i));
            }
            for(const e of events.filter(e=>e.status!=='CANCELLED' && (!filter.value||e.eventType===filter.value) && String(e.startAt).slice(0,10)<=key && String(e.endAt).slice(0,10)>=key)) {
                const b=button(e.title,()=>{ if(canEditEvents()){ planning={root,event:e,users}; planningStep(1); } else eventEditor(root,e,users,true); });
                b.className='calendar-event'; b.dataset.status=e.status; b.title=eventTypes[e.eventType]+' | '+eventDate(e.startAt); cell.append(b);
            }
            grid.append(cell);
        }
    }
    filter.onchange=draw;
    const wrap=el('div',null,'calendar-scroll');wrap.append(grid);
    content.replaceChildren(toolbar,el('p', canEditEvents() ? 'לחיצה על משבצת או על + פותחת טופס אירוע חדש. לחיצה על אירוע קיים מאפשרת להמשיך בתכנון.' : 'לחיצה על אירוע פותחת את פרטיו. אירועים מבוטלים אינם מוצגים.'),wrap);draw();
}
function taskEditor(root,event,row,users,refresh) {
    const form=$('editform'), parent=$('fields');parent.replaceChildren();$('editError').textContent='';$('save').hidden=false;
    $('editTitle').textContent=row?'עריכת משימה':'משימה חדשה';
    const values=row||{status:'PENDING',priority:'MEDIUM'};
    const specs=[['title','כותרת','text',200,true],['description','תיאור','textarea',20000],['assignedToId','אחראי/ת',{'':'ללא שיוך',...Object.fromEntries(users.filter(u=>u.enabled||String(u.id)===String(row?.assignedToId)).map(u=>[u.id,u.fullName]))}],['status','סטטוס',taskStatuses],['priority','דחיפות',taskPriorities],['dueAt','מועד יעד','datetime-local'],['reminderAt','מועד תזכורת','datetime-local'],['notes','הערות','textarea',20000]];
    for(const [key,title,type,max,required] of specs) {
        const l=el('label',title);let i;
        if(typeof type==='object'){i=el('select');for(const [k,v] of Object.entries(type))i.append(new Option(v,k));}
        else if(type==='textarea'){i=el('textarea');i.rows=3;i.maxLength=max;}
        else {i=el('input');i.type=type;i.required=!!required;if(max)i.maxLength=max;}
        i.name=key;i.value=type==='datetime-local'?String(values[key]??'').slice(0,16):String(values[key]??'');l.append(i);parent.append(l);
    }
    form.onsubmit=async e=>{
        e.preventDefault();const data={};
        for(const [key,,type] of specs){const v=form.elements[key].value;data[key]=key==='assignedToId'?(v?Number(v):null):type==='datetime-local'?(v||null):v.trim();}
        if(!data.title || (data.dueAt&&data.reminderAt&&data.reminderAt>data.dueAt)){$('editError').textContent='יש להזין כותרת ותזכורת שאינה מאוחרת ממועד היעד';return;}
        $('save').disabled=true;$('close').disabled=true;
        try{await api(row?root+'/tasks/'+row.id:root+'/events/'+event.id+'/tasks',row?'PUT':'POST',data);$('editor').close();await refresh();}
        catch(err){$('editError').textContent=err.message;}finally{$('save').disabled=false;$('close').disabled=false;}
    };$('editor').showModal();
}
async function renderTaskCenter(root,ticket,selected=null) {
    $('heading').textContent=selected?'משימות – '+selected.title:'משימות ותזכורות';$('message').textContent='';content.replaceChildren(el('p','טוען נתונים…'));
    const refresh=()=>renderTaskCenter(root,++generation,selected);
    try {
        const [events,users]=await Promise.all([selected?Promise.resolve([selected]):api(root+'/events'),api(root+'/users')]);
        const lists=await Promise.all(events.map(e=>api(root+'/events/'+e.id+'/tasks')));
        if(ticket!==generation)return;
        const tasks=lists.flatMap((rows,i)=>rows.map(t=>({task:t,event:events[i]})));
        const toolbar=el('div',null,'toolbar'), area=el('div',null,'task-grid'), metrics=el('div',null,'metrics');
        const search=el('input');search.placeholder='חיפוש משימה או אירוע';search.setAttribute('aria-label',search.placeholder);
        const filter=el('select');filter.setAttribute('aria-label','סינון משימות');
        for(const [k,v] of [['all','כל המשימות'],['mine','המשימות שלי'],['late','באיחור'],['reminder','תזכורות שהגיעו'],['COMPLETED','הושלמו'],['PENDING','ממתינות'],['IN_PROGRESS','בביצוע'],['CANCELLED','מבוטלות']])filter.append(new Option(v,k));
        const eventSelect=el('select');eventSelect.setAttribute('aria-label','אירוע למשימה חדשה');for(const e of events)eventSelect.append(new Option(e.title,e.id));
        toolbar.append(button('חזרה לאירועים',()=>{view='events';render();}),search,filter);
        if(canEditTrip()&&events.length){if(!selected)toolbar.append(eventSelect);toolbar.append(button('משימה חדשה',()=>taskEditor(root,selected||events.find(e=>String(e.id)===eventSelect.value),null,users,refresh)));}
        const late=t=>openTask(t)&&!!t.dueAt&&t.dueAt.slice(0,16)<localNow();
        const reminder=t=>openTask(t)&&!!t.reminderAt&&t.reminderAt.slice(0,16)<=localNow();
        function draw(){
            if(ticket!==generation)return;
            metrics.replaceChildren();area.replaceChildren();
            for(const [name,value] of [['משימות פתוחות',tasks.filter(x=>openTask(x.task)).length],['באיחור',tasks.filter(x=>late(x.task)).length],['תזכורות שהגיעו',tasks.filter(x=>reminder(x.task)).length],['הושלמו',tasks.filter(x=>x.task.status==='COMPLETED').length]]){const m=el('div',name,'metric');m.append(el('strong',value));metrics.append(m);}
            for(const {task:t,event:e} of tasks){
                const f=filter.value;if(f==='mine'&&String(t.assignedToId)!==String(me.id)||f==='late'&&!late(t)||f==='reminder'&&!reminder(t)||Object.hasOwn(taskStatuses,f)&&t.status!==f)continue;
                if(![t.title,e.title,t.description].some(v=>String(v??'').toLowerCase().includes(search.value.trim().toLowerCase())))continue;
                const card=el('article',null,'event-card task-card');card.dataset.priority=t.priority;
                card.append(el('h3',t.title),el('p',e.title),el('p',taskStatuses[t.status]+' | דחיפות: '+taskPriorities[t.priority]),el('p','אחראי/ת: '+(users.find(u=>String(u.id)===String(t.assignedToId))?.fullName||'ללא שיוך')),el('p','יעד: '+eventDate(t.dueAt)),el('p','תזכורת: '+eventDate(t.reminderAt)),el('p',t.description||''));
                if(late(t))card.append(el('strong','משימה באיחור','finance-warning'));
                if(reminder(t))card.append(el('p','מועד התזכורת הגיע','task-reminder'));
                if(canEditTrip())card.append(button('עריכה / שינוי סטטוס',()=>taskEditor(root,e,t,users,refresh)));
                area.append(card);
            }
            if(!area.children.length)area.append(el('p','אין משימות להצגה'));
        }
        search.oninput=draw;filter.onchange=draw;content.replaceChildren(toolbar,metrics,el('p','תזכורות מוצגות בתוך המערכת בעת פתיחת המסך או רענונו.'),button('רענון תזכורות',refresh),area);draw();
        if(selected) planningNav(root, selected, 5);
    }catch(err){if(ticket===generation){$('message').textContent=err.message;content.replaceChildren(button('חזרה לאירועים',()=>{view='events';render();}));}}
}
// Stage 16: reports and native XLSX export (no external dependencies).
function reportWorkbook(sheets) {
    const enc = new TextEncoder();
    const xml = v => String(v ?? '').replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\uFFFE\uFFFF]/g,'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
    const ns='http://schemas.openxmlformats.org/spreadsheetml/2006/main';
    const rel='http://schemas.openxmlformats.org/officeDocument/2006/relationships';
    const files={};
    const header='<?xml version="1.0" encoding="UTF-8" standalone="yes"?>';
    files['[Content_Types].xml']=header+'<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>'+sheets.map((s,i)=>`<Override PartName="/xl/worksheets/sheet${i+1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>`).join('')+'</Types>';
    const relationships=items=>header+'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'+items.join('')+'</Relationships>';
    files['_rels/.rels']=relationships([`<Relationship Id="rId1" Type="${rel}/officeDocument" Target="xl/workbook.xml"/>`]);
    files['xl/workbook.xml']=header+`<workbook xmlns="${ns}" xmlns:r="${rel}"><sheets>`+sheets.map((s,i)=>`<sheet name="${xml(s.name)}" sheetId="${i+1}" r:id="rId${i+1}"/>`).join('')+'</sheets></workbook>';
    files['xl/_rels/workbook.xml.rels']=relationships(sheets.map((s,i)=>`<Relationship Id="rId${i+1}" Type="${rel}/worksheet" Target="worksheets/sheet${i+1}.xml"/>`));
    const col=n=>{let s='';for(n++;n;n=Math.floor((n-1)/26))s=String.fromCharCode(65+(n-1)%26)+s;return s;};
    sheets.forEach((s,i)=>{
        const rows=[s.headers,...s.rows];
        files[`xl/worksheets/sheet${i+1}.xml`]=header+`<worksheet xmlns="${ns}"><sheetViews><sheetView workbookViewId="0" rightToLeft="1"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews><cols><col min="1" max="${s.headers.length}" width="24" customWidth="1"/></cols><sheetData>`+rows.map((r,j)=>`<row r="${j+1}">`+r.map((v,k)=>{const ref=col(k)+(j+1);return typeof v==='number'&&Number.isFinite(v)?`<c r="${ref}"><v>${v}</v></c>`:`<c r="${ref}" t="inlineStr"><is><t xml:space="preserve">${xml(v)}</t></is></c>`;}).join('')+'</row>').join('')+`</sheetData><autoFilter ref="A1:${col(s.headers.length-1)}${rows.length}"/></worksheet>`;
    });
    // ZIP store method, CRC32, UTF-8 names.
    const crc=bytes=>{let c=0xffffffff;for(const b of bytes){c^=b;for(let i=0;i<8;i++)c=(c>>>1)^((c&1)?0xedb88320:0);}return (c^0xffffffff)>>>0;};
    const parts=[], central=[];let offset=0,centralSize=0;
    for(const [name,value] of Object.entries(files)){
        const n=enc.encode(name),d=enc.encode(value),sum=crc(d);
        const h=new Uint8Array(30+n.length),a=new DataView(h.buffer);a.setUint32(0,0x04034b50,true);a.setUint16(4,20,true);a.setUint16(6,0x800,true);a.setUint16(12,33,true);a.setUint32(14,sum,true);a.setUint32(18,d.length,true);a.setUint32(22,d.length,true);a.setUint16(26,n.length,true);h.set(n,30);
        const c=new Uint8Array(46+n.length),b=new DataView(c.buffer);b.setUint32(0,0x02014b50,true);b.setUint16(4,20,true);b.setUint16(6,20,true);b.setUint16(8,0x800,true);b.setUint16(14,33,true);b.setUint32(16,sum,true);b.setUint32(20,d.length,true);b.setUint32(24,d.length,true);b.setUint16(28,n.length,true);b.setUint32(42,offset,true);c.set(n,46);parts.push(h,d);central.push(c);offset+=h.length+d.length;centralSize+=c.length;
    }
    const end=new Uint8Array(22),z=new DataView(end.buffer);z.setUint32(0,0x06054b50,true);z.setUint16(8,central.length,true);z.setUint16(10,central.length,true);z.setUint32(12,centralSize,true);z.setUint32(16,offset,true);
    return new Blob([...parts,...central,end],{type:'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'});
}
async function renderReports(root,ticket) {
    $('heading').textContent='מרכז דוחות'; $('message').textContent='';
    const toolbar=el('div',null,'toolbar'), filters=el('div',null,'report-filters'), area=el('div');
    const from=inputField(filters,['from','מתאריך','date'],null),to=inputField(filters,['to','עד תאריך','date'],null);
    const type=el('select');type.setAttribute('aria-label','סוג אירוע');type.append(new Option('כל סוגי האירועים',''));for(const [k,v] of Object.entries(eventTypes))type.append(new Option(v,k));
    const status=el('select');status.setAttribute('aria-label','סטטוס אירוע');status.append(new Option('כל הסטטוסים',''));for(const [k,v] of Object.entries(eventStatuses))status.append(new Option(v,k));
    const report=el('select');report.setAttribute('aria-label','סוג דוח');
    const names=['ניהולי','כספי','טיולים','משתתפים','הסעות','ספקים והצעות','משימות'];names.forEach((n,i)=>report.append(new Option(n,i)));
    const exportAll=button('ייצוא כל הדוחות Excel',()=>download(sheets)),exportOne=button('ייצוא דוח נבחר',()=>download([sheets[Number(report.value)]]));let sheets=[];
    const download=ss=>{if(!ss.length||ss.some(s=>!s))return;const url=URL.createObjectURL(reportWorkbook(ss)),a=el('a');a.href=url;a.download='SmartTrip-reports-'+today()+'.xlsx';document.body.append(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(url),30000);};
    exportAll.disabled=exportOne.disabled=true;
    toolbar.append(type,status,report,button('הפקת דוחות',load),exportOne,exportAll);content.replaceChildren(el('p','הסינון לפי חפיפה לתקופת האירוע. הסכומים כוללים את כל ההוצאות והתשלומים של האירועים שנבחרו, ולא רק תשלומים שבוצעו בתקופה.'),filters,toolbar,area);
    let run=0;
    function draw(){const s=sheets[Number(report.value)];if(!s)return;const rows=s.rows.map(r=>Object.fromEntries(r.map((v,i)=>[i,v])));const cols=s.headers.map((h,i)=>[i,h]);area.replaceChildren(el('h2',s.name),el('p',`${rows.length} רשומות`),table(rows,cols,false));}
    report.onchange=draw;
    async function load(){const current=++run;exportAll.disabled=exportOne.disabled=true;sheets=[];area.replaceChildren(el('p','טוען דוחות…'));$('message').textContent='';try{
        if(from.value&&to.value&&from.value>to.value)throw Error('תאריך התחלה חייב להיות לפני תאריך סיום');
        const [all,suppliers,classes,users]=await Promise.all([api(root+'/events'),api(root+'/suppliers'),api(root+'/classes'),api(root+'/users')]);
        const events=all.filter(e=>(!from.value||e.endAt.slice(0,10)>=from.value)&&(!to.value||e.startAt.slice(0,10)<=to.value)&&(!type.value||e.eventType===type.value)&&(!status.value||e.status===status.value));
        const data=[];for(const e of events){if(ticket!==generation||current!==run)return;const base=root+'/events/'+e.id;const [budget,transport,participants,buses,quotes,tasks]=await Promise.all(['budget','transport','participants','buses','quotes','tasks'].map(k=>api(base+'/'+k)));data.push({e,budget,transport,participants,buses,quotes,tasks});}
        if(ticket!==generation||current!==run)return;
        const find=(arr,id,key)=>arr.find(x=>String(x.id)===String(id))?.[key]||'—';
        const sum=(arr,key)=>arr.reduce((a,x)=>a+cents(x[key]??0),0)/100;
        const active=data.filter(x=>x.e.status!=='CANCELLED');const budgets=active.map(x=>x.budget);
        const late=t=>openTask(t)&&t.dueAt&&t.dueAt.slice(0,16)<localNow();
        sheets=[
            {name:'ניהולי',headers:['מדד','ערך'],rows:[['מתאריך',from.value||'ללא הגבלה'],['עד תאריך',to.value||'ללא הגבלה'],['סוג אירוע',eventTypes[type.value]||'הכל'],['סטטוס',eventStatuses[status.value]||'הכל'],['אירועים',data.length],['אירועים לא מבוטלים',active.length],['תקציב מאושר ללא אירועים מבוטלים',sum(budgets,'approvedBudget')],['הוצאות מאושרות ללא אירועים מבוטלים',sum(budgets,'approvedExpenses')],['שולם ללא אירועים מבוטלים',sum(budgets,'paidAmount')],['יתרה לתשלום ללא אירועים מבוטלים',sum(budgets,'remainingToPay')],['משימות פתוחות',data.flatMap(x=>x.tasks).filter(openTask).length],['משימות באיחור',data.flatMap(x=>x.tasks).filter(late).length]]},
            {name:'כספי',headers:['אירוע','סטטוס','תקציב ₪','הוצאות מאושרות ₪','שולם ₪','יתרה לתשלום ₪','תקציב פנוי ₪'],rows:data.map(({e,budget:b})=>[e.title,eventStatuses[e.status],b.approvedBudget,b.approvedExpenses,b.paidAmount,b.remainingToPay,b.availableBudget])},
            {name:'טיולים',headers:['אירוע','סוג','סטטוס','יעד','התחלה','סיום','משתתפים','אוטובוסים'],rows:data.map(({e,transport:t})=>[e.title,eventTypes[e.eventType],eventStatuses[e.status],e.destination,e.startAt,e.endAt,t.totalParticipants,t.busCount])},
            {name:'משתתפים',headers:['אירוע','כיתה','מתוכננים','מאושרים','מורים','מלווים','סה״כ'],rows:data.flatMap(({e,participants})=>participants.map(p=>[e.title,find(classes,p.classRoomId,'name'),p.plannedStudents,p.confirmedStudents,p.teacherCount,p.parentEscortCount,p.totalParticipants]))},
            {name:'הסעות',headers:['אירוע','אוטובוס','ספק','קיבולת','משובצים','פנויים','מאושר'],rows:data.flatMap(({e,buses})=>buses.map(b=>[e.title,b.busNumber,find(suppliers,b.supplierId,'companyName'),b.capacity,b.assignedPassengers,b.availableSeats,yes(b.confirmed)]))},
            {name:'ספקים והצעות',headers:['אירוע','ספק','תחום','הצעה','תאריך','תוקף','כולל מע״מ ₪','סטטוס'],rows:data.flatMap(({e,quotes})=>quotes.map(q=>[e.title,find(suppliers,q.supplierId,'companyName'),supplierTypes[find(suppliers,q.supplierId,'supplierType')]||'—',q.title,q.quoteDate,q.validUntil,q.totalAmount,quoteStatuses[q.status]]))},
            {name:'משימות',headers:['אירוע','משימה','אחראי','סטטוס','דחיפות','יעד','תזכורת','באיחור'],rows:data.flatMap(({e,tasks})=>tasks.map(t=>[e.title,t.title,find(users,t.assignedToId,'fullName'),taskStatuses[t.status],taskPriorities[t.priority],t.dueAt,t.reminderAt,yes(late(t))]))}
        ];exportAll.disabled=exportOne.disabled=false;draw();
    }catch(err){if(ticket===generation&&current===run){area.replaceChildren();$('message').textContent=err.message;}}}
    await load();
}

// Stage 17: subscription management
const subscriptionPlans={DEMO:[5,0,14],BASIC:[10,199,30],PROFESSIONAL:[30,349,30],PREMIUM:[100,549,30]};
function applyPlan(form){
    const [users,price,days]=subscriptionPlans[form.elements.licenseType.value];
    form.elements.maxUsers.value=users; form.elements.monthlyPrice.value=price;
    const start=new Date(form.elements.startAt.value); if(Number.isFinite(start.getTime()))form.elements.endAt.value=localDate(new Date(start.getTime()+days*86400000));
}
function subscriptionNotice(license){
    const panel=el('section',null,'panel subscription-panel');
    if(!license){panel.append(el('h2','אין רישיון בתוקף'));return panel;}
    const days=Math.max(0,Math.ceil((new Date(license.endAt)-Date.now())/86400000));
    panel.append(el('h2',label(license.licenseType)),el('p','תוקף עד: '+date(license.endAt)),el('p','ימים שנותרו: '+days),el('p','מגבלת משתמשים: '+license.maxUsers));
    if(days<=14)panel.append(el('p','הרישיון עומד להסתיים. יש לפנות למנהל המערכת לחידוש.','finance-warning'));
    return panel;
}
function showBlockedSubscription(state){
    $('nav').hidden=true; $('heading').textContent='גישה מוגבלת';
    content.replaceChildren(el('p',state.schoolActive?'אין רישיון בתוקף. יש לפנות למנהל המערכת לחידוש.':'בית הספר אינו פעיל.'),button('בדיקה מחדש',()=>boot()),button('שינוי סיסמה',()=>passwordForm()));
}
async function renderLicenseAdmin(ticket){
    const toolbar=el('div',null,'toolbar'), select=el('select'); select.setAttribute('aria-label','בית ספר');
    for(const school of schools)select.append(new Option(school.name,school.id));
    select.value=schoolId??'';select.onchange=()=>{schoolId=select.value;render();};toolbar.append(select);
    if(!schoolId){content.replaceChildren(el('p','יש ליצור בית ספר תחילה'));return;}
    const root='/api/schools/'+schoolId;
    const [rows,users]=await Promise.all([api(root+'/licenses'),api(root+'/users')]);if(ticket!==generation)return;
    toolbar.append(button('רישיון חדש',()=>editor(null)));
    const active=rows.find(l=>l.valid), panel=subscriptionNotice(active);
    panel.append(el('p','משתמשים פעילים: '+users.filter(u=>u.enabled).length));
    const grid=el('div',null,'event-grid');
    for(const l of rows){const card=el('article',null,'event-card');card.append(el('h2',label(l.licenseType)),el('p',label(l.status)+(l.valid?' · בתוקף':' · לא בתוקף')),el('p',date(l.startAt)+' – '+date(l.endAt)),el('p','מחיר חודשי: '+money(l.monthlyPrice)),el('p','מגבלת משתמשים: '+l.maxUsers),button('עריכה / הארכה',()=>editor(l)));grid.append(card);}
    if(!rows.length)grid.append(el('p','אין רישיונות לבית הספר'));
    content.replaceChildren(toolbar,panel,grid);
}


let planning = null;
const planningLabels = ['אירוע חדש / פרטי אירוע','משתתפים ואוטובוסים','הצעות מחיר','תקציב ותשלומים','מסמכים','משימות ותזכורות'];
async function planningStep(index) {
    const p = planning;
    if (!p) return;
    if (index === 0) { eventEditor(p.root,p.event,p.users,false,null,true); return; }
    if (index === 5) { await renderTaskCenter(p.root, ++generation, p.event); return; }
    await [null,renderTrip,renderQuotes,renderFinance,renderDocuments][index](p.root,p.event);
}
function planningNav(root,event,index) {
    if (!planning || planning.root !== root || planning.event.id !== event.id) return;
    const panel=el('section',null,'planning-panel');
    panel.append(el('h2',`שלב ${index+1} מתוך ${planningLabels.length} — ${planningLabels[index]}`));
    const steps=el('div',null,'planning-steps');
    planningLabels.forEach((label,i)=>{const b=button(`${i+1}. ${label}`,()=>planningStep(i));b.disabled=i===index;steps.append(b);});
    const actions=el('div',null,'toolbar');
    actions.append(button('הקודם',()=>planningStep(index-1)),button(index===planningLabels.length-1?'סיום וחזרה ללוח השנה':'המשך לשלב הבא',()=>{if(index===planningLabels.length-1){view='calendar';render();}else planningStep(index+1);}),button('שמירה ויציאה ללוח השנה',()=>{view='calendar';render();}));
    panel.append(steps,el('p','יש לשמור כל רשומה בטופס שלה לפני המעבר. ניתן להשלים פרטים בהמשך.'),actions);
    content.prepend(panel);
}

boot();

function credentialsForm(row) {
    const own = !row;
    const f = el('form', null, 'panel');
    f.append(el('h2', own ? 'שינוי פרטי החשבון שלי' : 'עדכון פרטי התחברות: ' + row.fullName));
    const name = inputField(f, ['username','שם משתמש','text',100,true], (row || me).username);
    const old = own ? inputField(f,['currentPassword','סיסמה נוכחית','password',128,true]) : null;
    if(old){old.minLength=1;old.autocomplete='current-password';}
    const pw = inputField(f,['newPassword','סיסמה חדשה (ריק = ללא שינוי)','password',128,false]);
    const confirmPw = inputField(f,['confirm','אימות סיסמה חדשה','password',128,false]);
    const toggle = el('input'); toggle.type='checkbox';
    const l = el('label','הצגת הסיסמה החדשה'); l.prepend(toggle); f.append(l);
    toggle.onchange=()=>{pw.type=confirmPw.type=toggle.checked?'text':'password';};
    if(!own) f.append(button('יצירת סיסמה זמנית',()=>{const bytes=crypto.getRandomValues(new Uint8Array(18));pw.value=confirmPw.value=Array.from(bytes,b=>b.toString(16).padStart(2,'0')).join('');toggle.checked=true;toggle.onchange();}));
    if(!own) f.append(el('p','סיסמה חדשה תחייב שינוי בכניסה הבאה. הסיסמה הקיימת אינה ניתנת להצגה.'));
    const error=el('p'); error.setAttribute('role','alert');
    const save=el('button','שמירה'); const cancel=button('חזרה',()=>{f.reset();if(own)view='dashboard';render();});
    f.append(error,save,cancel); content.replaceChildren(f); $('heading').textContent='פרטי התחברות';
    const url=own?'/api/me/credentials':`/api/schools/${row.schoolId}/users/${row.id}/credentials`;
    f.onsubmit=async e=>{e.preventDefault();error.textContent='';if(pw.value!==confirmPw.value){error.textContent='הסיסמאות אינן תואמות';return;}
        if(!name.value.trim()){error.textContent='שם משתמש חובה';return;}
        save.disabled=cancel.disabled=true;
        try{await api(url,'POST',{username:name.value.trim(),newPassword:pw.value||null,...(own?{currentPassword:old.value}:{})});
            f.reset();if(own){location.replace('/login.html');return;}await render();$('message').textContent='פרטי ההתחברות עודכנו בהצלחה';
        }catch(e){error.textContent=e.message;}finally{save.disabled=cancel.disabled=false;}
    };
}
