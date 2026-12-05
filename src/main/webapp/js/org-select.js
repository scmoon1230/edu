// User registration: EDU -> first organization -> second organization.
document.addEventListener('DOMContentLoaded', function () {
    const selects = [1, 2, 3].map(level => document.getElementById('orgLevel' + level));
    if (selects.some(select => !select)) return;
    const selectedOrg = document.getElementById('selectedOrgId');
    const orgForm = selectedOrg.form;
    let initializing = true;
    const status = document.getElementById('userOrgStatus');
    const retry = document.getElementById('userOrgRetry');
    const requests = [null, null, null];
    const errors = ['', '', ''];
    let retryLoad = null;
    function reset(index, label) {
        if (requests[index]) requests[index].abort();
        requests[index] = null;
        selects[index].replaceChildren(new Option(label, ''));
        selects[index].disabled = true;
        selects[index].removeAttribute('aria-busy');
        errors[index] = '';
    }
    function showStatus() {
        status.textContent = errors.filter(Boolean).join(' ');
        retry.hidden = !retryLoad;
    }
    async function load(index, parentId) {
        reset(index, '-- 부서 조회 중 --');
        const request = new AbortController();
        requests[index] = request;
        selects[index].setAttribute('aria-busy', 'true');
        try {
            const optionsPath = orgForm.hasAttribute('data-application-form')
                ? '/user/apply/orgOptions?' : '/user/orgOptions?';
            const response = await fetch(contextPath + optionsPath + new URLSearchParams({parentId}), {
                credentials: 'same-origin', cache: 'no-store',
                headers: {'Accept': 'application/json'}, signal: request.signal
            });
            if (response.redirected || !response.ok) throw new Error();
            const items = await response.json();
            if (!Array.isArray(items) || items.some(item => typeof item.id !== 'string' || typeof item.nm !== 'string')) throw new Error();
            if (requests[index] !== request) return;
            selects[index].replaceChildren(new Option(items.length ? '-- 선택 --' : '-- 하위 부서 없음 --', ''));
            items.forEach(item => selects[index].add(new Option(item.nm, item.id)));
            selects[index].disabled = initializing || !items.length;
            retryLoad = null;
            return true;
        } catch (error) {
            if (error.name === 'AbortError' || requests[index] !== request) return;
            selects[index].replaceChildren(new Option('-- 부서 조회 실패 --', ''));
            errors[index] = (index + 1) + '단계 부서를 조회하지 못했습니다.';
            retryLoad = () => load(index, parentId);
        } finally {
            if (requests[index] === request) {
                requests[index] = null;
                selects[index].removeAttribute('aria-busy');
                showStatus();
            }
        }
    }
    selects.forEach((select, index) => select.addEventListener('change', function () {
        if (initializing) return;
        retryLoad = null;
        for (let child = index + 1; child < selects.length; child++)
            reset(child, '-- ' + child + '단계 부서를 먼저 선택하세요 --');
        selectedOrg.value = selects[2].value || selects[1].value || selects[0].value;
        showStatus();
        if (index < 2 && select.value) load(index + 1, select.value);
    }));
    retry.addEventListener('click', () => { if (retryLoad) retryLoad(); });
    async function initialize() {
        initializing = true;
        selects.forEach(select => { select.disabled = true; });
        orgForm.dataset.orgInitializing = 'true';
        try {
            const initial = Array.from(document.querySelectorAll('#userOrgInitialPath [data-id]'));
            if (!await load(0, 'EDU')) { retryLoad = initialize; showStatus(); return; }
            for (let index = 0; index < initial.length && index < 3; index++) {
                const {id, nm} = initial[index].dataset;
                // Preserve an existing inactive organization until the user explicitly changes it.
                if (!Array.from(selects[index].options).some(option => option.value === id))
                    selects[index].add(new Option(nm + ' (현재 소속)', id));
                selects[index].disabled = true;
                selects[index].value = id;
                if (index < 2 && !await load(index + 1, id)) { retryLoad = initialize; showStatus(); return; }
            }
        } finally {
            initializing = false;
            selects.forEach(select => { select.disabled = select.options.length <= 1; });
            orgForm.dataset.orgInitializing = 'false';
        }
    }
    initialize();
});