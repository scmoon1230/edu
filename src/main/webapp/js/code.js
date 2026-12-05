



function goCodeList(page) {
    if (document.getElementById('codeListResults')) {
        return loadCodeList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/code/list';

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

function goCodeDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/code/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'page', value: page }
		, { name: 'cd', value: id }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

async function submitCodeWrite() {
    const form = document.getElementById('codeWriteForm');
    if (form.dataset.submitting === 'true') return;
    if (!validateCodeForm('codeWriteForm')) return;
    form.method = 'post';
    form.action = contextPath + '/code/doWrite';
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
function cancelCodeWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/code/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deleteCode() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/code/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goCodeUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/code/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitCodeUpdate() {
    const form = document.getElementById('codeUpdateForm');
    if (form.dataset.submitting === 'true') return;
    if (!validateCodeForm('codeUpdateForm')) return;
    form.method = 'post';
    form.action = contextPath + '/code/doUpdate';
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
function cancelCodeUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/code/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'cd', value: document.getElementById('codeUpdateForm').elements['cd'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validateCodeForm(formId) {
	const form = document.getElementById(formId);
	const group = form.elements['grp'];
	const code = form.elements['cd'];
	if (!group || !group.value.trim()) {
		alert('코드 그룹을 입력하세요.');
		if (group) group.focus();
		return false;
	}
	if (!code || !code.value.trim()) {
		alert('코드를 입력하세요.');
		if (code) code.focus();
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

let codeListRequest = null;

function codeListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function codeDetailLink(code, page) {
    const link = codeListElement('a', '', code.nm ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goCodeDetail(page, code.cd);
    });
    return link;
}

function renderCodeList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['grp', '그룹'], ['nm', '코드명'], ['cd', '코드'],
            ['sort', '정렬순서'], ['useYn', '사용'], ['regDate', '등록일시']
        ];
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = codeListElement('th');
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
                goCodeList(1);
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
        items.forEach(code => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'nm') cell.appendChild(codeDetailLink(code, pageInfo.page));
                else if (field === 'regDate') cell.textContent = formatRegistrationDate(code.regDate);
                else cell.textContent = code[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = codeListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(code => {
            const card = codeListElement('div', 'content-card');
            const title = codeListElement('div', 'content-card-title');
            const link = codeDetailLink(code, pageInfo.page);
            const codeValue = codeListElement('span', 'code-list-value', '(' + (code.cd ?? '') + ')');
            link.append(document.createTextNode(' '), codeValue);
            title.appendChild(link);
            const info = codeListElement('div', 'content-card-info');
            info.appendChild(codeListElement('span', '', '그룹: ' + (code.grp ?? '')));
            info.appendChild(codeListElement('span', '', '정렬순서: ' + (code.sort ?? '')));
            card.appendChild(title);

            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(codeListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = codeListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goCodeList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = codeListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goCodeList);
}

async function loadCodeList(page) {
    const results = document.getElementById('codeListResults');
    const status = document.getElementById('codeListStatus');
    if (codeListRequest) codeListRequest.abort();
    const request = new AbortController();
    codeListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/code/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (codeListRequest !== request) return;
        if (!Array.isArray(data.codeList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderCodeList(results, data.codeList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && codeListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (codeListRequest === request) {
            finishLoading();
            codeListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('codeListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goCodeList();
    });
    loadCodeList(Number(results.dataset.page) || 1);
});
