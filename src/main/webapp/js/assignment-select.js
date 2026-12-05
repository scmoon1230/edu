document.addEventListener('DOMContentLoaded', function () {
    const picker = document.getElementById('assignmentPicker');
    if (!picker) return;
    const dialog = document.getElementById('assignmentDialog');
    const open = document.getElementById('assignmentOpen');
    const confirm = document.getElementById('assignmentConfirm');
    const cancel = document.getElementById('assignmentCancel');
    const yearSelect = document.getElementById('assignmentYearSelect');
    const tree = document.getElementById('assignmentTree');
    const status = document.getElementById('assignmentStatus');
    const retry = document.getElementById('assignmentRetry');
    const selectedBox = document.getElementById('assignmentSelected');
    const inputs = document.getElementById('assignmentInputs');
    const form = picker.closest('form');
    const single = form.hasAttribute('data-application-form');
    const key = (year, id) => JSON.stringify([year, id]);
    let selected = new Map();
    let draft = new Map();
    let request = 0;
    for (const node of document.querySelectorAll('#assignmentInitial [data-id]')) {
        const {year, id, name} = node.dataset;
        if (year && id) selected.set(key(year, id), {year, id, name});
    }
    function renderSelected() {
        selectedBox.replaceChildren();
        inputs.replaceChildren();
        const marker = document.createElement('input');
        marker.type = 'hidden'; marker.name = 'assignmentsPresent'; marker.value = '1';
        inputs.appendChild(marker);
        const rows = [...selected.values()].sort((a,b) => b.year.localeCompare(a.year) || a.name.localeCompare(b.name));
        if (!rows.length) selectedBox.textContent = '선택된 부서가 없습니다.';
        for (const entry of rows) {
            const row = document.createElement('div');
            const label = document.createElement('span');
            label.textContent = entry.year + '년: ' + entry.name;
            const remove = document.createElement('button');
            remove.type = 'button'; remove.textContent = '삭제'; remove.className = 'btn btn-secondary';
            remove.setAttribute('aria-label', entry.year + '년 ' + entry.name + ' 삭제');
            remove.addEventListener('click', () => { selected.delete(key(entry.year, entry.id)); renderSelected(); });
            row.append(label, document.createTextNode(' '), remove);
            selectedBox.appendChild(row);
            for (const [name, value] of [['assignmentYear', entry.year], ['assignmentOrgId', entry.id]]) {
                const field = document.createElement('input');
                field.type = 'hidden'; field.name = name; field.value = value; inputs.appendChild(field);
            }
        }
    }
    async function load(year) {
        const sequence = ++request;
        status.textContent = '부서를 조회 중입니다.'; tree.replaceChildren(); confirm.disabled = true; retry.hidden = true;
        try {
            const url = contextPath + (single ? '/user/apply/orgTree' : '/user/orgTree') + (year ? '?' + new URLSearchParams({year}) : '');
            const response = await fetch(url, {credentials:'same-origin', headers:{Accept:'application/json'}});
            if (response.redirected || !response.ok) throw new Error();
            const data = await response.json();
            if (sequence !== request) return;
            const years = [...new Set([data.currentYear, ...data.years, data.year])];
            yearSelect.replaceChildren(...years.map(value => new Option(value, value)));
            yearSelect.value = data.year;
            const nodes = data.nodes || [];
            const byId = new Map(nodes.map(node => [node.id, node]));
            const children = new Map();
            for (const node of nodes) {
                const parent = node.parentId && node.parentId !== node.id && byId.has(node.parentId) ? node.parentId : '';
                if (!children.has(parent)) children.set(parent, []);
                children.get(parent).push(node);
            }
            function organizationPath(node) {
                const names = [];
                const visited = new Set();
                let current = node;
                while (current && !visited.has(current.id)) {
                    visited.add(current.id);
                    if (current.id.toUpperCase() !== 'EDU') names.unshift(current.nm || current.id);
                    current = byId.get(current.parentId);
                }
                return names.join(' / ') || node.nm || node.id;
            }
            const rendered = new Set();
            function render(node, list, path) {
                if (path.has(node.id) || rendered.has(node.id)) return;
                rendered.add(node.id);
                const item = document.createElement('li');
                const label = document.createElement('label');
                const box = document.createElement('input');
                box.type = single ? 'radio' : 'checkbox';
                if (single) box.name = 'assignmentTreeChoice';
                const entry = {year:data.year, id:node.id, name:organizationPath(node)};
                box.checked = draft.has(key(entry.year, entry.id));
                box.addEventListener('change', () => {
                    if (box.checked) {
                        if (single) draft.clear();
                        draft.set(key(entry.year, entry.id), entry);
                    }
                    else draft.delete(key(entry.year, entry.id));
                });
                const subs = (children.get(node.id) || []).filter(child => !path.has(child.id) && child.id !== node.id);
                if (subs.length) {
                    const toggle = document.createElement('button');
                    toggle.type = 'button';
                    toggle.className = 'assignment-tree-toggle';
                    const ul = document.createElement('ul');
                    const expanded = path.size === 0;
                    function setExpanded(value) {
                        ul.hidden = !value;
                        toggle.textContent = value ? '−' : '+';
                        toggle.setAttribute('aria-expanded', String(value));
                        toggle.setAttribute('aria-label', (node.nm || node.id) + (value ? ' 접기' : ' 펼치기'));
                    }
                    toggle.addEventListener('click', () => setExpanded(ul.hidden));
                    setExpanded(expanded);
                    item.appendChild(toggle);
                    label.append(box, document.createTextNode(' ' + (node.nm || node.id) + ' (' + node.id + ')'));
                    item.append(label, ul);
                    list.appendChild(item);
                    const next = new Set(path); next.add(node.id);
                    subs.forEach(child => render(child, ul, next));
                } else {
                    label.append(box, document.createTextNode(' ' + (node.nm || node.id) + ' (' + node.id + ')'));
                    item.appendChild(label); list.appendChild(item);
                }
            }
            const root = document.createElement('ul');
            (children.get('') || []).forEach(node => render(node, root, new Set()));
            nodes.forEach(node => render(node, root, new Set()));
            tree.appendChild(root);
            status.textContent = nodes.length ? '' : '해당 연도에 선택 가능한 부서가 없습니다.';
            confirm.disabled = false;
        } catch (error) {
            if (sequence !== request) return;
            status.textContent = '부서 목록을 불러오지 못했습니다. 다시 조회해 주세요.';
            retry.hidden = false;
        }
    }
    function close() { dialog.hidden = true; open.focus(); }
    open.addEventListener('click', () => {
        draft = new Map(selected);
        dialog.hidden = false;
        load();
        yearSelect.focus();
    });
    yearSelect.addEventListener('change', () => load(yearSelect.value));
    retry.addEventListener('click', () => load(yearSelect.value));
    confirm.addEventListener('click', () => { selected = new Map(draft); renderSelected(); close(); });
    cancel.addEventListener('click', close);
    dialog.addEventListener('keydown', event => { if (event.key === 'Escape') { event.preventDefault(); close(); } });
    form.addEventListener('submit', () => renderSelected());
    renderSelected();
});