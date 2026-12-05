document.addEventListener('DOMContentLoaded', () => {
    const year = document.getElementById('assignYear');
    const tree = document.getElementById('assignTree');
    const treeStatus = document.getElementById('assignTreeStatus');
    const membersStatus = document.getElementById('assignMembersStatus');
    const membersTitle = document.getElementById('assignMembersTitle');
    const members = document.getElementById('assignMembers');
    let treeRequest = 0;
    let memberRequest = 0;

    function clearMembers(message) {
        memberRequest++;
        members.hidden = true;
        membersTitle.textContent = '소속 구성원';
        membersStatus.textContent = message;
    }
    function renderMembers(id, values, kind) {
        const list = document.getElementById(id);
        list.replaceChildren();
        if (!values.length) {
            const empty = document.createElement('li');
            empty.textContent = '소속된 ' + kind + (kind === '교사' ? '가 없습니다.' : '이 없습니다.');
            list.appendChild(empty);
            return;
        }
        for (const person of values) {
            const item = document.createElement('li');
            const name = person.nm || person.id || '';
            item.textContent = name;
            list.appendChild(item);
        }
    }
    async function selectOrg(node, button, orgPath) {
        const selectedYear = year.value;
        const seq = ++memberRequest;
        tree.querySelectorAll('.assign-node[aria-current]').forEach(el => el.removeAttribute('aria-current'));
        button.setAttribute('aria-current', 'true');
        members.hidden = true;
        membersTitle.textContent = orgPath;
        membersStatus.textContent = '구성원을 조회 중입니다.';
        try {
            const params = new URLSearchParams({year: selectedYear, orgId: node.id});
            const response = await fetch(contextPath + '/assign/members?' + params, {
                credentials: 'same-origin', headers: {Accept:'application/json'}
            });
            if (response.redirected || !response.ok) throw new Error();
            const data = await response.json();
            if (seq !== memberRequest) return;
            if (!Array.isArray(data.users) || !Array.isArray(data.students)) throw new Error();
            renderMembers('assignUsers', data.users, '교사');
            renderMembers('assignStudents', data.students, '학생');
            membersStatus.textContent = selectedYear + '년 · 교사 ' + data.users.length + '명 · 학생 ' + data.students.length + '명';
            members.hidden = false;
        } catch (error) {
            if (seq === memberRequest) membersStatus.textContent = '구성원을 조회하지 못했습니다. 부서를 다시 선택하세요.';
        }
    }
    async function loadTree(selectedYear) {
        const seq = ++treeRequest;
        clearMembers('부서를 선택하세요.');
        tree.replaceChildren();
        treeStatus.textContent = '부서를 조회 중입니다.';
        try {
            const query = selectedYear ? '?' + new URLSearchParams({year:selectedYear}) : '';
            const response = await fetch(contextPath + '/user/orgTree' + query, {
                credentials: 'same-origin', headers: {Accept:'application/json'}
            });
            if (response.redirected || !response.ok) throw new Error();
            const data = await response.json();
            if (seq !== treeRequest) return;
            if (!Array.isArray(data.nodes) || !Array.isArray(data.years)) throw new Error();
            const years = [...new Set([data.currentYear, ...data.years, data.year])];
            year.replaceChildren(...years.map(value => new Option(value, value)));
            year.value = data.year;
            const nodes = data.nodes;
            const byId = new Map(nodes.map(node => [node.id, node]));
            const children = new Map();
            for (const node of nodes) {
                const parent = node.parentId && node.parentId !== node.id && byId.has(node.parentId) ? node.parentId : '';
                if (!children.has(parent)) children.set(parent, []);
                children.get(parent).push(node);
            }
            const rendered = new Set();
            function render(node, list, path) {
                if (rendered.has(node.id) || path.has(node.id)) return;
                rendered.add(node.id);
                const item = document.createElement('li');
                const descendants = (children.get(node.id) || []).filter(child => !path.has(child.id) && child.id !== node.id);
                let nested;
                if (descendants.length) {
                    const toggle = document.createElement('button');
                    toggle.type = 'button';
                    toggle.className = 'assign-toggle';
                    nested = document.createElement('ul');
                    const setExpanded = expanded => {
                        nested.hidden = !expanded;
                        toggle.textContent = expanded ? '−' : '+';
                        toggle.setAttribute('aria-expanded', String(expanded));
                        toggle.setAttribute('aria-label', (node.nm || node.id) + (expanded ? ' 접기' : ' 펼치기'));
                    };
                    setExpanded(path.size === 0);
                    toggle.addEventListener('click', () => setExpanded(nested.hidden));
                    item.appendChild(toggle);
                }
                const button = document.createElement('button');
                button.type = 'button';
                button.className = 'assign-node';
                button.textContent = node.nm || node.id;
                const names = [];
                const seen = new Set();
                let current = node;
                while (current && current.id !== 'EDU' && !seen.has(current.id)) {
                    seen.add(current.id);
                    names.unshift(current.nm || current.id);
                    current = byId.get(current.parentId);
                }
                button.addEventListener('click', () => selectOrg(node, button, names.join(' / ')));
                item.appendChild(button);
                list.appendChild(item);
                if (nested) {
                    item.appendChild(nested);
                    const next = new Set(path);
                    next.add(node.id);
                    descendants.forEach(child => render(child, nested, next));
                }
            }
            const root = document.createElement('ul');
            (children.get('') || []).forEach(node => render(node, root, new Set()));
            nodes.forEach(node => render(node, root, new Set()));
            tree.appendChild(root);
            treeStatus.textContent = nodes.length ? '' : '해당 연도에 표시할 부서가 없습니다.';
        } catch (error) {
            if (seq === treeRequest) treeStatus.textContent = '부서 조직도를 불러오지 못했습니다. 페이지를 새로고침해 주세요.';
        }
    }
    year.addEventListener('change', () => loadTree(year.value));
    loadTree();
});