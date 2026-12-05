



function goOrgList(page) {
    if (document.getElementById('orgListResults')) {
        return loadOrgList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/org/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	if (page != undefined ) {
		const fields = [
			{ name: 'page', value: page }
		];
		appendHiddenInputs(form, fields);
	}

	document.body.appendChild(form);
	form.submit();
}

function goOrgDetail(page, id, year) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/org/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'page', value: page }
		, { name: 'id', value: id }, { name: 'year', value: year }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

async function submitOrgWrite() {
    const form = document.getElementById('orgWriteForm');
    if (form.dataset.submitting === 'true') return;
    if (!validateOrgForm('orgWriteForm')) return;
    form.method = 'post';
    form.action = contextPath + '/org/doWrite';
    form.querySelectorAll('[data-search-copy]').forEach(element => element.remove());
    for (const field of getSearchParaFormData()) {
        if (form.elements[field.name]) continue;
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = field.name;
        input.value = field.value;
        input.dataset.searchCopy = 'true';
        form.appendChild(input);
    }
    await saveFormAsync(form);
}
function cancelOrgWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/org/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

let orgDeleting = false;
async function deleteOrg() {
    if (orgDeleting || !confirm('삭제하시겠습니까?')) return;
    orgDeleting = true;
    try {
        const params = new URLSearchParams();
        getSearchParaFormData().forEach(field => params.set(field.name, field.value));
        const response = await fetch(contextPath + '/org/delete', {
            method: 'POST', headers: {'Accept': 'application/json'},
            credentials: 'same-origin', body: params
        });
        if (response.redirected || response.status === 401) throw new Error('로그인 후 다시 시도하세요.');
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || '삭제에 실패했습니다.');
        window.location.assign(data.redirectUrl);
    } catch (error) {
        alert(error.message || '삭제에 실패했습니다.');
        orgDeleting = false;
    }
}
function goOrgUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/org/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitOrgUpdate() {
    const form = document.getElementById('orgUpdateForm');
    if (form.dataset.submitting === 'true') return;
    if (!validateOrgForm('orgUpdateForm')) return;
    form.method = 'post';
    form.action = contextPath + '/org/doUpdate';
    form.querySelectorAll('[data-search-copy]').forEach(element => element.remove());
    for (const field of getSearchParaFormData()) {
        if (form.elements[field.name]) continue;
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = field.name;
        input.value = field.value;
        input.dataset.searchCopy = 'true';
        form.appendChild(input);
    }
    await saveFormAsync(form);
}
function cancelOrgUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/org/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'id', value: document.getElementById('orgUpdateForm').elements['id'].value }, { name: 'year', value: document.getElementById('orgUpdateForm').elements['year'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateOrgForm(formId) {
	const form = document.getElementById(formId);
	const org = form.elements['id'];
	if (!form.reportValidity()) return false;
	if (!org || !org.value.trim()) {
		alert('부서 ID를 입력하세요.');
		if (org) org.focus();
		return false;
	}
	return true;
}

function getSearchParaFormData() {
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}

//////////////////////////////////////////////////

let orgListRequest = null;

function orgListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function orgDetailLink(org, page) {
    const link = orgListElement('a', '', org.nm ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goOrgDetail(page, org.id, org.year);
    });
    return link;
}

function formatOrgParent(org) {
    const id = org.parentId ?? '';
    return org.parentNm ? (id ? id + ' (' + org.parentNm + ')' : org.parentNm) : id;
}

function renderOrgList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['year', '연도'], ['parentId', '상위 부서'], ['id', '부서'], ['nm', '부서명'],
            ['sort', '정렬순서'], ['useYn', '사용'], ['regDate', '등록일시']
        ];
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = orgListElement('th');
            cell.scope = 'col';
            const active = pageInfo.sortField === field;
            const direction = active ? pageInfo.sortDirection : '';
            cell.setAttribute('aria-sort', active
                ? (direction === 'desc' ? 'descending' : 'ascending') : 'none');
            cell.className = 'code-sort-header';
            cell.textContent = label + (active ? (direction === 'desc' ? ' ▼' : ' ▲') : '');
            cell.tabIndex = 0;
            cell.setAttribute('aria-label', label + ' ' +
                (active && direction === 'asc' ? '내림차순' : '오름차순') + ' 정렬');
            cell.addEventListener('click', function() {
                const form = document.getElementById('searchParaForm');
                const sortField = form.elements['sortField'];
                const sortDirection = form.elements['sortDirection'];
                sortDirection.value = sortField.value === field && sortDirection.value === 'asc'
                    ? 'desc' : 'asc';
                sortField.value = field;
                goOrgList(1);
            });
            cell.addEventListener('keydown', function(event) {
                if (event.key === 'Enter' || event.key === ' ') {
                    event.preventDefault();
                    cell.click();
                }
            });
            heading.appendChild(cell);
        });
        head.appendChild(heading);

        const body = document.createElement('tbody');
        items.forEach(org => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'nm') cell.appendChild(orgDetailLink(org, pageInfo.page));
                else if (field === 'parentId') cell.textContent = formatOrgParent(org);
                else if (field === 'regDate') cell.textContent = formatRegistrationDate(org.regDate);
                else cell.textContent = org[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = orgListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(org => {
            const card = orgListElement('div', 'content-card');
            const title = orgListElement('div', 'content-card-title');
            const link = orgDetailLink(org, pageInfo.page);
            const orgValue = orgListElement('span', 'code-list-value', '(' + (org.id ?? '') + ')');
            link.append(document.createTextNode(' '), orgValue);
            title.appendChild(link);
            const info = orgListElement('div', 'content-card-info');
            info.appendChild(orgListElement('span', '', '연도: ' + (org.year ?? '')));
            info.appendChild(orgListElement('span', '', '상위 부서: ' + formatOrgParent(org)));
            info.appendChild(orgListElement('span', '', '정렬순서: ' + (org.sort ?? '')));
            card.appendChild(title);

            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(orgListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = orgListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goOrgList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = orgListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goOrgList);
}

async function loadOrgList(page) {
    const results = document.getElementById('orgListResults');
    const status = document.getElementById('orgListStatus');
    if (orgListRequest) orgListRequest.abort();
    const request = new AbortController();
    orgListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/org/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (orgListRequest !== request) return;
        if (!Array.isArray(data.orgList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderOrgList(results, data.orgList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && orgListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (orgListRequest === request) {
            finishLoading();
            orgListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('orgListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goOrgList();
    });
    loadOrgList(Number(results.dataset.page) || 1);
});

async function createNextYearOrg(button) {
    if (!confirm('기존 내년 부서 정보를 삭제하고 올해 부서 정보로 다시 생성합니다. 내년 부서에 연결된 배정 정보에 영향을 줄 수 있습니다. 계속하시겠습니까?')) return;
    button.disabled = true;
    try {
        const response = await fetch(contextPath + '/org/createNextYear', {method: 'POST', headers: {'Accept': 'application/json'}, credentials: 'same-origin'});
        if (response.redirected || response.status === 401) throw new Error('로그인 후 다시 시도하세요.');
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || '내년 부서 생성에 실패했습니다.');
        alert(data.year + '년 부서 ' + data.count + '건을 생성했습니다.');
        window.location.assign(contextPath + '/org/list?searchYear=' + encodeURIComponent(data.year));
    } catch (error) { alert(error.message || '내년 부서 생성에 실패했습니다.'); button.disabled = false; }
}