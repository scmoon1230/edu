function isValidRegistrationId(value) {
    return /^[A-Za-z0-9.!#$%&'*+\/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+$/.test(value) && !value.split('@')[0].startsWith('.') && !value.split('@')[0].endsWith('.') && !value.includes('..');
}

function validateRegistrationId(element) {
    if (!element || !element.value || !isValidRegistrationId(element.value)) {
        alert('아이디는 이메일 주소 형식으로 입력하세요.');
        if (element) element.focus();
        return false;
    }
    return true;
}

function checkIdUnique() {
	let menuNm = window.location.pathname.split('/')[1];	//alert(menuNm);

	const idField = menuNm === 'user' ? 'loginId' : 'id';
	const id = document.getElementById(menuNm+'WriteForm').elements[idField].value;
	if (!id) {
		resetIdCheck();
		return;
	}
	if (!isValidRegistrationId(id)) {
        resetIdCheck('아이디는 이메일 주소 형식으로 입력하세요.');
        return;
    }
	const xhr = new XMLHttpRequest();
	xhr.open('GET', contextPath + '/'+menuNm+'/checkIdUnique?' + idField + '=' + encodeURIComponent(id), true);
	xhr.onreadystatechange = function() {
		if (xhr.readyState === XMLHttpRequest.DONE) {
			if (document.getElementById(menuNm+'WriteForm').elements[idField].value !== id) {
				return;
			}
			if (xhr.status === 200) {
				const response = JSON.parse(xhr.responseText);
				isIdUnique = response.isUnique === true;
				checkedId = isIdUnique ? id : '';
				const message = document.getElementById('idCheckMessage');
				if (response.isUnique) {
					message.textContent = '사용 가능한 아이디입니다.';
					message.style.color = 'green';
				} else {
					message.textContent = '이미 사용 중인 아이디입니다.';
					message.style.color = 'red';
				}
			} else {
				resetIdCheck('중복 확인 중 오류가 발생했습니다.');
			}
		}
	};
	xhr.send();
}

function resetIdCheck(message = '') {
	isIdUnique = false;
	checkedId = '';
	const element = document.getElementById('idCheckMessage');
	if (element) {
		element.textContent = message;
		element.style.color = message ? 'red' : '';
	}
}

function appendHiddenInputs(form, fields) {
	fields.forEach(item => {
		if (!item.value) return;
		const input = document.createElement('input');
		input.type = 'hidden';
		input.name = item.name;
		input.value = item.value;
		form.appendChild(input);
	});
}


function confirmAttachmentDeletion(form) {
    if (!form.querySelector('input[name="deleteAttachIds"]:checked:not(:disabled)')) return true;
    return confirm('파일삭제를 선택한 경우 삭제한 파일을 복구할 수 없습니다.\n저장하시겠습니까?');
}

// Native submissions (for example, Enter) also require deletion confirmation.
document.addEventListener('submit', function(event) {
    if (event.defaultPrevented) return;
    const form = event.target;
    if (form.matches('form[id$="UpdateForm"]') && !confirmAttachmentDeletion(form)) {
        event.preventDefault();
    }
});


function showAttachmentUploadError(files, message) {
    const input = Array.from(document.querySelectorAll('input[type="file"][name="files"]'))
        .find(element => element.files === files);
    if (!input) return;
    const form = input.form;
    if (form) form.querySelectorAll('.upload-error').forEach(element => element.remove());
    if (!message) return;
    const error = document.createElement('p');
    error.className = 'upload-error';
    error.setAttribute('role', 'alert');
    error.textContent = message;
    input.insertAdjacentElement('afterend', error);
    input.focus();
}

function validateAttachmentFiles(files) {
    showAttachmentUploadError(files, '');
    const executableExtensions = new Set([
        'exe', 'com', 'dll', 'sys', 'scr', 'cpl', 'msi', 'msp', 'mst',
        'bat', 'cmd', 'ps1', 'psm1', 'psd1', 'vbs', 'vbe', 'js', 'jse', 'wsf', 'wsh', 'hta',
        'sh', 'bash', 'zsh', 'ksh', 'run', 'bin', 'app', 'dmg', 'pkg', 'deb', 'rpm',
        'jar', 'war', 'class', 'jsp', 'jspx', 'php', 'phtml', 'asp', 'aspx', 'cgi', 'pl', 'py', 'rb'
    ]);
    for (const file of files) {
        const name = file.name.replace(/\\/g, '/').split('/').pop().trimEnd().replace(/[. ]+$/, '');
        const dot = name.lastIndexOf('.');
        const extension = dot < 0 ? '' : name.substring(dot + 1).toLowerCase();
        if (executableExtensions.has(extension)) {
            showAttachmentUploadError(files, '실행파일은 첨부할 수 없습니다.');
            return false;
        }
    }
    return true;
}

// Cover normal browser submissions as well as the menu-specific submit functions.
document.addEventListener('submit', function(event) {
    if (event.defaultPrevented) return;
    const input = event.target.querySelector('input[type="file"][name="files"]');
    if (input && !validateAttachmentFiles(input.files)) event.preventDefault();
});


function formatAttachmentSummary(item) {
    const count = Number(item.attachmentCount) || 0;
    if (count <= 0) return '';
    const sizeMb = (Number(item.attachmentTotalKb) || 0) / 1024;
    return count + '개 / ' + sizeMb.toFixed(2) + ' MB';
}


// Fetch one file at a time, retaining the existing per-file authorization checks.
async function downloadAllAttachments(button) {
    if (button.disabled) return;
    const panel = button.closest('.attachment-panel');
    const links = Array.from(panel.querySelectorAll('.attachment-list .attachment-download'));
    const status = panel.querySelector('.attachment-download-status');
    const originalLabel = button.textContent;
    let requested = 0;
    button.disabled = true;
    status.hidden = false;
    try {
        for (const link of links) {
            const name = link.closest('.attachment-row').querySelector('.attachment-name').textContent;
            status.textContent = (requested + 1) + ' / ' + links.length + ' 다운로드 중: ' + name;
            const response = await fetch(link.href, {credentials: 'same-origin', cache: 'no-store'});
            if (response.redirected || !response.ok ||
                !/^attachment\b/i.test(response.headers.get('Content-Disposition') || '')) {
                throw new Error(name + ' 파일을 내려받지 못했습니다. 로그인 상태와 파일을 확인하세요.');
            }
            const blob = await response.blob();
            const objectUrl = URL.createObjectURL(blob);
            const download = document.createElement('a');
            download.href = objectUrl;
            download.download = name;
            download.hidden = true;
            document.body.appendChild(download);
            try {
                download.click();
                requested++;
            } finally {
                download.remove();
                // Allow the browser time to consume the Blob before releasing it.
                setTimeout(() => URL.revokeObjectURL(objectUrl), 30000);
            }
            button.textContent = requested + ' / ' + links.length;
            // Space out browser download requests; the next fetch starts afterward.
            await new Promise(resolve => setTimeout(resolve, 1000));
        }
        status.textContent = requested + '개 파일의 다운로드를 요청했습니다. 브라우저에서 여러 파일 다운로드 허용을 요청하면 허용하세요.';
    } catch (error) {
        status.textContent = requested + '개 다운로드 요청 후 중단되었습니다. ' +
            (error instanceof TypeError ? '네트워크 연결을 확인하세요.' : error.message);
    } finally {
        button.disabled = false;
        button.textContent = originalLabel;
    }
}


// A modal top-layer overlay blocks pointer and keyboard access to the whole page.
// Call the returned function to remove it and restore scrolling/focus.
function showScreenSpinner(label = '처리 중...') {
    const overlay = document.createElement('dialog');
    overlay.className = 'screen-spinner-overlay';
    overlay.setAttribute('aria-label', label);
    const content = document.createElement('div');
    content.className = 'screen-spinner-content';
    const spinner = document.createElement('span');
    spinner.className = 'submit-spinner';
    spinner.setAttribute('aria-hidden', 'true');
    const status = document.createElement('span');
    status.setAttribute('role', 'status');
    status.textContent = label;
    content.append(spinner, status);
    overlay.appendChild(content);
    overlay.addEventListener('cancel', event => event.preventDefault());
    const originalOverflow = document.body.style.overflow;
    document.body.appendChild(overlay);
    overlay.showModal();
    document.body.style.overflow = 'hidden';
    let removed = false;
    return function hideScreenSpinner() {
        if (removed) return;
        removed = true;
        overlay.close();
        overlay.remove();
        document.body.style.overflow = originalOverflow;
    };
}

const listLoadingStates = new WeakMap();

function beginListLoading(results) {
    const previous = listLoadingStates.get(results);
    const state = {
        hideSpinner: previous ? previous.hideSpinner : showScreenSpinner('목록 조회 중...')
    };
    listLoadingStates.set(results, state);
    results.setAttribute('aria-busy', 'true');
    return function finishListLoading() {
        if (listLoadingStates.get(results) !== state) return;
        listLoadingStates.delete(results);
        results.setAttribute('aria-busy', 'false');
        state.hideSpinner();
    };
}

// Returns an idempotent restore callback; null means a submission is already active.
function beginFormSubmission(form, label = '저장 중...') {
    if (form.dataset.submitting === 'true' || document.querySelector('.screen-spinner-overlay[open]')) return null;
    const controls = Array.from(form.querySelectorAll('button, input[type="submit"], input[type="button"]'))
        .map(element => ({element, disabled: element.disabled}));
    const originalBusy = form.getAttribute('aria-busy');
    const hideSpinner = showScreenSpinner(label);
    form.dataset.submitting = 'true';
    form.setAttribute('aria-busy', 'true');
    controls.forEach(({element}) => { element.disabled = true; });
    let restored = false;
    return function finishFormSubmission() {
        if (restored) return;
        restored = true;
        delete form.dataset.submitting;
        if (originalBusy === null) form.removeAttribute('aria-busy');
        else form.setAttribute('aria-busy', originalBusy);
        controls.forEach(({element, disabled}) => { element.disabled = disabled; });
        hideSpinner();
    };
}

async function saveFormAsync(form, prepare) {
    if (form.dataset.submitting === 'true') return;
    const deletesAttachments = form.querySelector('input[name="deleteAttachIds"]:checked:not(:disabled)');
    if (deletesAttachments) {
        if (!confirmAttachmentDeletion(form)) return;
    } else if (!confirm('저장하시겠습니까?')) {
        return;
    }


    const finish = beginFormSubmission(form);
    if (!finish) return;
    form.querySelectorAll('.form-submit-error, .upload-error').forEach(element => element.remove());
    try {
        if (prepare && !await prepare()) {
            finish();
            return;
        }
        const body = new FormData(form);
        const response = await fetch(form.action, {
            method: 'POST',
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'},
            body
        });
        if (response.redirected || response.status === 401) {
            throw new Error('로그인 상태를 확인한 뒤 다시 시도하세요.');
        }
        if (!(response.headers.get('Content-Type') || '').includes('application/json')) {
            throw new Error('저장 결과를 확인할 수 없습니다. 저장 여부를 확인한 뒤 다시 시도하세요.');
        }
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || '저장하지 못했습니다. 입력 내용을 확인하세요.');
        if (typeof data.redirectUrl !== 'string' || !data.redirectUrl) {
            throw new Error('이동할 화면을 확인할 수 없습니다. 저장 여부를 확인하세요.');
        }
        // Keep the buttons locked until the successful navigation finishes.
        window.location.assign(data.redirectUrl);
    } catch (error) {
        finish();
        const message = document.createElement('p');
        message.className = 'form-submit-error';
        message.setAttribute('role', 'alert');
        message.tabIndex = -1;
        message.textContent = error instanceof TypeError
            ? '연결이 끊겨 저장 결과를 확인할 수 없습니다. 저장 여부를 확인한 뒤 다시 시도하세요.'
            : error.message;
        form.querySelector('.btn-group').insertAdjacentElement('beforebegin', message);
        message.focus();
    }
}

// Native submits and Enter use the same menu-specific validation as the save button.
document.addEventListener('submit', function(event) {
    const form = event.target;
    if (!form.matches('form[data-async-submit]')) return;
    event.preventDefault();
    const submit = window[form.dataset.asyncSubmit];
    if (typeof submit === 'function') submit();
}, true);

// Keep the selected row count in the same search form used by detail navigation.
function renderRecordPerPage(results, pageInfo, goList) {
    const field = (document.getElementById('searchParaForm') || document.getElementById('studentSearchForm')).elements.recordPerPage;
    field.value = pageInfo.recordPerPage;
    results.dataset.page = pageInfo.page;
    const select = document.createElement('select');
    select.className = 'record-per-page';
    select.setAttribute('aria-label', '페이지당 표시 건수');
    const options = recordPerPageOptions;
    options.forEach(size => {
        const option = document.createElement('option');
        option.value = size;
        option.textContent = size;
        select.appendChild(option);
    });
    select.value = String(pageInfo.recordPerPage);
    select.addEventListener('change', async () => {
        select.disabled = true;
        try {
            const response = await fetch(contextPath + '/pagePreference', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: new URLSearchParams({size: select.value})
            });
            if (!response.ok || response.redirected) throw new Error('Unable to save page size');
            field.value = select.value;
            goList(1);
        } catch (error) {
            select.value = field.value;
            select.disabled = false;
            alert('페이지당 표시 건수를 저장하지 못했습니다. 다시 시도해 주세요.');
        }
    });
    results.querySelector('.pagination-total').appendChild(select);
}
// Enlarge attachment previews without navigating away from the detail page.
function openAttachmentImage(preview) {
    if (document.querySelector('.attachment-image-dialog')) return;
    const dialog = document.createElement('dialog');
    dialog.className = 'attachment-image-dialog';
    dialog.setAttribute('aria-label', '첨부 이미지 확대 보기. 이미지를 클릭하거나 Escape 키를 누르면 닫힙니다.');
    const image = document.createElement('img');
    image.src = preview.currentSrc || preview.src;
    image.alt = preview.alt;
    dialog.appendChild(image);
    dialog.addEventListener('click', () => dialog.close());
    dialog.addEventListener('close', () => {
        dialog.remove();
        preview.focus({preventScroll: true});
    }, {once: true});
    document.body.appendChild(dialog);
    dialog.showModal();
}

document.addEventListener('click', event => {
    const preview = event.target.closest('.attachment-preview img');
    if (preview) openAttachmentImage(preview);
});

document.addEventListener('keydown', event => {
    if (event.key !== 'Enter' && event.key !== ' ') return;
    if (!event.target.matches('.attachment-preview img')) return;
    event.preventDefault();
    openAttachmentImage(event.target);
});

function formatRegistrationDate(value) {
    if (!value) return '';
    const match = String(value).match(/^(\d{4}-\d{2}-\d{2})[ T](\d{2}:\d{2})/);
    return match ? match[1] + ' ' + match[2] : '';
}
function appendRegistrationDate(container, value) {
    const date = document.createElement('span');
    date.className = 'list-registration-date';
    date.textContent = formatRegistrationDate(value);
    container.appendChild(date);
}
function formatAssignments(item) {
    return (item.assignments || []).map(a =>
        (a.year ? a.year + '년: ' : '연도 미지정: ') + (a.orgNm || a.orgId || '미지정')
    ).join(' · ');
}
// List search controls use each page's existing submit handler.
window.addEventListener('load', function () {
    const form = document.querySelector('.search-panel form#searchParaForm, .search-panel form#studentSearchForm');
    if (!form) return;
    form.addEventListener('change', function (event) {
        const field = event.target;
        if (field.form !== form || field.disabled) return;
        if (field.tagName === 'SELECT' || (field.tagName === 'INPUT'
                && ['checkbox', 'date'].includes(field.type))) {
            form.requestSubmit();
        }
    });
    form.addEventListener('keydown', function (event) {
        if (event.key !== 'Enter' || event.isComposing || event.keyCode === 229
                || event.repeat || event.defaultPrevented) return;
        const field = event.target;
        if (field.form !== form || field.disabled || field.tagName !== 'INPUT'
                || !['text', 'search', 'tel', 'email', 'url', 'number'].includes(field.type)) return;
        event.preventDefault();
        form.requestSubmit();
    });
});