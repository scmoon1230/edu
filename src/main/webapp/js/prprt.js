



function goPrprtList(page) {
    if (document.getElementById('prprtListResults')) {
        return loadPrprtList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/prprt/list';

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

function goPrprtDetail(page, id) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/prprt/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'page', value: page }
		, { name: 'prprtKey', value: id }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

async function submitPrprtWrite() {
    const form = document.getElementById('prprtWriteForm');
    if (form.dataset.submitting === 'true') return;
    if (!validatePrprtForm('prprtWriteForm')) return;
    form.method = 'post';
    form.action = contextPath + '/prprt/doWrite';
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
function cancelPrprtWrite() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/prprt/list';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function deletePrprt() {
	if (!confirm('삭제하시겠습니까?')) return;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/prprt/delete';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

function goPrprtUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/prprt/update';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	document.body.appendChild(form);
	form.submit();
}

async function submitPrprtUpdate() {
    const form = document.getElementById('prprtUpdateForm');
    if (form.dataset.submitting === 'true') return;
    if (!validatePrprtForm('prprtUpdateForm')) return;
    form.method = 'post';
    form.action = contextPath + '/prprt/doUpdate';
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
function cancelPrprtUpdate() {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/prprt/detail';

	const searchParaFields = getSearchParaFormData();
	appendHiddenInputs(form, searchParaFields);

	const fields = [
		{ name: 'prprtKey', value: document.getElementById('prprtUpdateForm').elements['prprtKey'].value }
	];
	appendHiddenInputs(form, fields);

	document.body.appendChild(form);
	form.submit();
}

//////////////////////////////////////////////////

function validatePrprtForm(formId) {
	const form = document.getElementById(formId);
	const prprt = form.elements['prprtKey'];
	if (!prprt || !prprt.value.trim()) {
		alert('설정 키를 입력하세요.');
		if (prprt) prprt.focus();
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

let prprtListRequest = null;

function prprtListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function prprtDetailLink(prprt, page) {
    const link = prprtListElement('a', '', prprt.prprtKey ?? '');
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        goPrprtDetail(page, prprt.prprtKey);
    });
    return link;
}

function renderPrprtList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['prprtKey', '설정 키'], ['prprtValue', '설정값'],
            ['defaultValue', '기본값'], ['useYn', '사용'], ['regDate', '등록일시']
        ];
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = prprtListElement('th');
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
                goPrprtList(1);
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
        items.forEach(prprt => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'prprtKey') cell.appendChild(prprtDetailLink(prprt, pageInfo.page));
                else if (field === 'regDate') cell.textContent = formatRegistrationDate(prprt.regDate);
                else cell.textContent = prprt[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = prprtListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(prprt => {
            const card = prprtListElement('div', 'content-card');
            const title = prprtListElement('div', 'content-card-title');
            const link = prprtDetailLink(prprt, pageInfo.page);
            const prprtValue = prprtListElement('span', 'prprt-list-value', '설정값: ' + (prprt.prprtValue ?? ''));
            link.append(document.createTextNode(' '), prprtValue);
            title.appendChild(link);
            const info = prprtListElement('div', 'content-card-info');
            info.appendChild(prprtListElement('span', '', '사용: ' + (prprt.useYn ?? '')));
            info.appendChild(prprtListElement('span', '', '기본값: ' + (prprt.defaultValue ?? '')));
            card.appendChild(title);

            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(prprtListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = prprtListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goPrprtList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = prprtListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goPrprtList);
}

async function loadPrprtList(page) {
    const results = document.getElementById('prprtListResults');
    const status = document.getElementById('prprtListStatus');
    if (prprtListRequest) prprtListRequest.abort();
    const request = new AbortController();
    prprtListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/prprt/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (prprtListRequest !== request) return;
        if (!Array.isArray(data.prprtList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderPrprtList(results, data.prprtList, data.pageInfo);
        status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && prprtListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (prprtListRequest === request) {
            finishLoading();
            prprtListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('prprtListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goPrprtList();
    });
    loadPrprtList(Number(results.dataset.page) || 1);
});
