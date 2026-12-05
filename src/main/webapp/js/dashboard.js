document.addEventListener('DOMContentLoaded', () => {
    const select = document.getElementById('dashboardYear');
    const status = document.getElementById('dashboardStatus');
    const container = document.getElementById('dashboardOrganizations');
    let request = null;

    function render(nodes, statistics) {
        const statsByOrg = new Map(statistics.organizations.map(item => [String(item.orgId).toUpperCase(), item]));
        const children = new Map();
        for (const node of nodes) {
            if (typeof node.id !== 'string' || typeof node.parentId !== 'string') continue;
            const parent = node.parentId.toUpperCase();
            if (!children.has(parent)) children.set(parent, []);
            children.get(parent).push(node);
        }
        function card(node, level, ancestors) {
            const section = document.createElement(level === 1 ? 'details' : 'section');
            section.className = 'dashboard-org dashboard-level-' + level;
            const title = document.createElement('h' + (level + 2));
            title.textContent = node.nm || node.id;
            if (level === 1) {
                const summary = document.createElement('summary');
                summary.appendChild(title);
                section.appendChild(summary);
            } else {
                section.appendChild(title);
            }
            if (level === 3) {
                const stats = statsByOrg.get(node.id.toUpperCase());
                const studentCount = stats ? Number(stats.studentCount) : 0;
                const attendanceCount = stats ? Number(stats.attendanceCount) : 0;
                const opportunities = studentCount * statistics.sundays;
                const details = document.createElement('div');
                details.className = 'dashboard-statistics';
                const students = document.createElement('p');
                students.textContent = '학생: ' + studentCount.toLocaleString('ko-KR') + '명';
                const attendance = document.createElement('p');
                attendance.textContent = '출석률: ' + (opportunities ? (attendanceCount * 100 / opportunities).toFixed(1) + '%' : '-');
                details.append(students, attendance);
                section.appendChild(details);
            }
            if (level < 3) {
                const next = new Set(ancestors);
                next.add(node.id.toUpperCase());
                const items = (children.get(node.id.toUpperCase()) || [])
                    .filter(child => !next.has(child.id.toUpperCase()));
                if (items.length) {
                    const group = document.createElement('div');
                    group.className = 'dashboard-children';
                    items.forEach(child => group.appendChild(card(child, level + 1, next)));
                    section.appendChild(group);
                }
            }
            return section;
        }
        const roots = children.get('EDU') || [];
        const fragment = document.createDocumentFragment();
        roots.forEach(node => {
            if (node.id.toUpperCase() !== 'EDU') fragment.appendChild(card(node, 1, new Set(['EDU'])));
        });
        container.replaceChildren(fragment);
        status.textContent = container.childElementCount ? '' : '선택한 연도의 부서 조직이 없습니다.';
    }

    async function load(year) {
        if (request) request.abort();
        const current = new AbortController();
        request = current;
        container.replaceChildren();
        status.textContent = '부서 조직을 불러오는 중입니다.';
        container.setAttribute('aria-busy', 'true');
        try {
            const query = year ? '?' + new URLSearchParams({year}) : '';
            const response = await fetch(contextPath + '/user/orgTree' + query, {
                credentials: 'same-origin', cache: 'no-store',
                headers: {'Accept': 'application/json'}, signal: current.signal
            });
            if (response.redirected || !response.ok) throw new Error();
            const data = await response.json();
            if (!Array.isArray(data.years) || !Array.isArray(data.nodes) || typeof data.year !== 'string') throw new Error();
            if (request !== current) return;
            const years = Array.from(new Set([...data.years.filter(value => typeof value === 'string'), data.year]))
                .sort((a, b) => b.localeCompare(a));
            select.replaceChildren(...years.map(value => new Option(value + '년', value)));
            select.value = data.year;
            select.disabled = false;
            const statsResponse = await fetch(contextPath + '/dashboard/statistics?' + new URLSearchParams({year: data.year}), {
                credentials: 'same-origin', cache: 'no-store',
                headers: {'Accept': 'application/json'}, signal: current.signal
            });
            if (statsResponse.redirected || !statsResponse.ok) throw new Error();
            const statistics = await statsResponse.json();
            if (request !== current) return;
            if (statistics.year !== data.year || !Array.isArray(statistics.organizations)
                    || !Number.isInteger(statistics.sundays)) throw new Error();
            render(data.nodes, statistics);
        } catch (error) {
            if (error.name !== 'AbortError' && request === current) {
                status.textContent = '부서 조직을 불러오지 못했습니다. 페이지를 새로고침해 주세요.';
            }
        } finally {
            if (request === current) {
                container.removeAttribute('aria-busy');
                request = null;
            }
        }
    }
    select.addEventListener('change', () => load(select.value));
    load();
});
