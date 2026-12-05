



function goConnectList(page) {
    if (document.getElementById('connectListResults')) {
        return loadConnectList(page === undefined ? 1 : page);
    }
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/connect/list';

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

function goConnectDetail(params) {
	const form = document.createElement('form');
	form.method = 'post';
	form.action = contextPath+'/connect/detail';

	Object.entries(params).forEach(([key, value]) => {
		if (value === null || value === undefined || value === '') return;
		const input = document.createElement('input');
		input.type = 'hidden';
		input.name = key;
		input.value = value;
		form.appendChild(input);
	});

	document.body.appendChild(form);
	form.submit();
}

function getSearchParaFormData() {
	const form = document.getElementById('searchParaForm');
	const formData = new FormData(form);
	return Array.from(formData.entries()).map(([name, value]) => ({
	    name,
	    value
	}));
}


let connectListRequest = null;

function connectListElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined && text !== null) element.textContent = text;
    return element;
}

function connectDetailLink(connect, page) {
    const link = connectListElement('a', '', '/' + (connect.typeCd ?? '') + (connect.path ?? ''));
    link.href = '#';
    link.addEventListener('click', function(event) {
        event.preventDefault();
        const params = Object.fromEntries(getSearchParaFormData().map(field => [field.name, field.value]));
        params.page = page;
        params.seq = connect.seq;
        goConnectDetail(params);
    });
    return link;
}

function renderConnectList(results, items, pageInfo) {
    const list = results.querySelector('.content-list');
    const table = list.querySelector('table');
    if (table) {	// pc 화면
        const columns = [
            ['path', '접속경로'], ['userNm', '교사'], ['date', '접속일시']
        ];
        const head = document.createElement('thead');
        const heading = document.createElement('tr');
        columns.forEach(([field, label]) => {
            const cell = connectListElement('th');
            cell.scope = 'col';
            const active = pageInfo.sortField === field;
            const direction = active ? pageInfo.sortDirection : '';
            cell.setAttribute('aria-sort', active
                ? (direction === 'desc' ? 'descending' : 'ascending') : 'none');
            cell.className = 'connect-sort-header';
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
                goConnectList(1);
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
        items.forEach(connect => {
            const row = document.createElement('tr');
            columns.forEach(([field]) => {
                const cell = document.createElement('td');
                if (field === 'path') cell.appendChild(connectDetailLink(connect, pageInfo.page));
                else if (field === 'userNm') cell.textContent = (connect.userNm ?? '') + ' (' + (connect.userId ?? '') + ')';
                else cell.textContent = connect[field] ?? '';
                row.appendChild(cell);
            });
            body.appendChild(row);
        });
        if (!items.length) {
            const row = document.createElement('tr');
            const cell = connectListElement('td', 'content-empty', '데이터가 없습니다.');
            cell.colSpan = columns.length;
            row.appendChild(cell);
            body.appendChild(row);
        }
        table.querySelector('thead').replaceWith(head);
        table.querySelector('tbody').replaceWith(body);

    } else {	// mobile 화면
        const cards = document.createDocumentFragment();
        items.forEach(connect => {
            const card = connectListElement('div', 'content-card');
            const title = connectListElement('div', 'content-card-title');
            title.appendChild(connectDetailLink(connect, pageInfo.page));
            const info = connectListElement('div', 'content-card-info');
            info.appendChild(connectListElement('span', '', (connect.userNm ?? '') + ' (' + (connect.userId ?? '') + ')'));
            info.appendChild(connectListElement('span', '', connect.date ?? ''));
            card.appendChild(title);
            card.appendChild(info);
            cards.appendChild(card);
        });
        if (!items.length) cards.appendChild(connectListElement('div', 'content-empty', '데이터가 없습니다.'));
        list.replaceChildren(cards);
    }

    const pagination = document.createDocumentFragment();
    function addPage(label, page, active) {
        const button = connectListElement('button', active ? 'active' : '', label);
        button.type = 'button';
        if (active) button.setAttribute('aria-current', 'page');
        button.addEventListener('click', () => goConnectList(page));
        pagination.appendChild(button);
    }
    if (pageInfo.prev) addPage('이전', pageInfo.startPage - 1, false);
    for (let page = pageInfo.startPage; page <= pageInfo.endPage; page++) {
        addPage(String(page), page, page === pageInfo.page);
    }
    if (pageInfo.next) addPage('다음', pageInfo.endPage + 1, false);
    results.querySelector('.pagination').replaceChildren(pagination);
    const total = connectListElement('strong', '', pageInfo.totalRecordCount);
    results.querySelector('.pagination-total').replaceChildren(total, document.createTextNode('건'));
    renderRecordPerPage(results, pageInfo, goConnectList);
}

async function loadConnectList(page) {
    const results = document.getElementById('connectListResults');
    const status = document.getElementById('connectListStatus');
    if (connectListRequest) connectListRequest.abort();
    const request = new AbortController();
    connectListRequest = request;
    const params = new URLSearchParams();
    getSearchParaFormData().forEach(field => params.set(field.name, field.value));
    params.set('page', page);
    const finishLoading = beginListLoading(results);
    // status.textContent = '조회 중입니다.';
    try {
        const response = await fetch(contextPath + '/connect/listContent', {
            method: 'POST',
            headers: { 'Accept': 'application/json' },
            body: params,
            credentials: 'same-origin',
            signal: request.signal
        });
        if (!response.ok) throw new Error('List request failed');
        const data = await response.json();
        if (connectListRequest !== request) return;
        if (!Array.isArray(data.connectList) || !data.pageInfo
                || !Number.isInteger(data.pageInfo.page)
                || !Number.isInteger(data.pageInfo.totalRecordCount)
                || !Number.isInteger(data.pageInfo.startPage)
                || !Number.isInteger(data.pageInfo.endPage)) {
            throw new Error('Invalid list response');
        }
        renderConnectList(results, data.connectList, data.pageInfo);
        // status.textContent = '';
    } catch (error) {
        if (error.name !== 'AbortError' && connectListRequest === request) {
            status.textContent = '목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도해 주세요.';
        }
    } finally {
        if (connectListRequest === request) {
            finishLoading();
            connectListRequest = null;
        }
    }
}

window.addEventListener('load', function() {
    const results = document.getElementById('connectListResults');
    if (!results) return;

    document.getElementById('searchParaForm').addEventListener('submit', function(event) {
        event.preventDefault();
        goConnectList();
    });
    loadConnectList(Number(results.dataset.page) || 1);
});
