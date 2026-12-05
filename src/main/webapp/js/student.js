function studentParams() {
    const form=document.getElementById('studentSearchForm');
    return form?new URLSearchParams(new FormData(form)):new URLSearchParams(location.search);
}
function studentNavigate(page,id) {
    const params=studentParams();params.delete('id');
    if(id)params.set('id',id);
    location.assign(contextPath+'/student/'+page+'?'+params.toString());
}
function goStudentList(){studentNavigate('list');}
function goStudentWrite(){studentNavigate('write');}
function goStudentDetail(id){studentNavigate('detail',id);}
function goStudentUpdate(){studentNavigate('update',document.getElementById('studentRecord').dataset.id);}
function cancelStudentForm(){
    const form=document.getElementById('studentForm');
    studentNavigate(form.dataset.mode==='update'?'detail':'list',form.elements.id?.value);
}
async function submitStudentForm(){
    const form=document.getElementById('studentForm');
    if(form.dataset.submitting==='true'||!form.reportValidity())return;
    form.querySelectorAll('[data-search-copy]').forEach(el=>el.remove());
    studentParams().forEach((value,name)=>{
        if(form.elements[name]||name==='id')return;
        const input=document.createElement('input');input.type='hidden';input.name=name;input.value=value;input.dataset.searchCopy='true';form.appendChild(input);
    });
    form.action=contextPath+'/student/'+(form.dataset.mode==='update'?'doUpdate':'doWrite');
    await saveFormAsync(form);
}
let studentDeleting=false;
async function deleteStudent(){
    if(studentDeleting||!confirm('삭제하시겠습니까?'))return;
    studentDeleting=true;
    try{
        const params=studentParams();params.set('id',document.getElementById('studentRecord').dataset.id);
        const response=await fetch(contextPath+'/student/delete',{method:'POST',credentials:'same-origin',headers:{Accept:'application/json'},body:params});
        if(response.redirected||response.status===401)throw new Error('로그인 후 다시 시도하세요.');
        const data=await response.json();if(!response.ok)throw new Error(data.message||'삭제에 실패했습니다.');
        location.assign(data.redirectUrl);
    }catch(error){studentDeleting=false;alert(error.message||'삭제에 실패했습니다.');}
}
function studentElement(tag,text,className){
    const el=document.createElement(tag);if(text!=null)el.textContent=text;if(className)el.className=className;return el;
}
let studentListRequest=null;
async function loadStudentList(page){
    const form=document.getElementById('studentSearchForm');
    const from=form.elements.searchBirthFrom;
    const to=form.elements.searchBirthTo;
    if(to)to.setCustomValidity(from && from.value && to.value && from.value>to.value ? '생년월일 종료일은 시작일 이후로 선택하세요.' : '');
    if(!form.reportValidity())return;
    const results=document.getElementById('studentListResults');
    const status=document.getElementById('studentListStatus');
    if(studentListRequest)studentListRequest.abort();
    const request=new AbortController();studentListRequest=request;
    const params=studentParams();params.set('page',page);
    const finish=beginListLoading(results);status.textContent='';
    try{
        const response=await fetch(contextPath+'/student/listContent',{method:'POST',credentials:'same-origin',headers:{Accept:'application/json'},body:params,signal:request.signal});
        if(response.redirected||!response.ok)throw new Error();
        const data=await response.json();
        if(!Array.isArray(data.studentList)||!data.pageInfo||!Number.isInteger(data.pageInfo.page))throw new Error();
        if(studentListRequest!==request)return;
        renderStudentList(results,data.studentList,data.pageInfo);
        document.getElementById('studentSearchForm').elements.page.value=data.pageInfo.page;
    }catch(error){if(error.name!=='AbortError'&&studentListRequest===request)status.textContent='학생 목록을 조회하지 못했습니다. 검색 버튼을 눌러 다시 시도하세요.';}
    finally{if(studentListRequest===request){finish();studentListRequest=null;}}
}
function renderStudentList(results,items,info){
    const list=results.querySelector('.content-list');const table=list.querySelector('table');
    function nameLink(item){const link=studentElement('a',item.nm||'이름 없음');link.href='#';link.addEventListener('click',event=>{event.preventDefault();goStudentDetail(item.id);});return link;}
    if(table){
        const columns=[['nm','학생명'],['orgNm','소속부서'],['phone','전화'],['birth','생년월일'],['useYn','사용'],['regDate','등록일시']
		];
        const head=document.createElement('thead');const heading=document.createElement('tr');
        columns.forEach(([field,label])=>{
            const th=studentElement('th',label,'user-sort-header');th.scope='col';th.tabIndex=0;
            const active=info.sortField===field;th.setAttribute('aria-sort',active?(info.sortDirection==='desc'?'descending':'ascending'):'none');
            if(active)th.textContent+=info.sortDirection==='desc'?' ▼':' ▲';
            th.addEventListener('click',()=>{const form=document.getElementById('studentSearchForm');form.elements.sortDirection.value=form.elements.sortField.value===field&&form.elements.sortDirection.value==='asc'?'desc':'asc';form.elements.sortField.value=field;loadStudentList(1);});
            th.addEventListener('keydown',event=>{if(event.key==='Enter'||event.key===' '){event.preventDefault();th.click();}});heading.appendChild(th);
        });head.appendChild(heading);
        const body=document.createElement('tbody');
        items.forEach(item=>{const row=document.createElement('tr');columns.forEach(([field])=>{const td=document.createElement('td');if(field==='nm')td.appendChild(nameLink(item));else td.textContent=(field==='orgNm'?formatAssignments(item):field==='regDate'?formatRegistrationDate(item.regDate):field==='birth'?item.birthDate:item[field])??'';row.appendChild(td);});body.appendChild(row);});
        if(!items.length){const row=document.createElement('tr');const cell=studentElement('td','데이터가 없습니다.','content-empty');cell.colSpan=columns.length;row.appendChild(cell);body.appendChild(row);}
        table.replaceChildren(head,body);
    }else{
        const cards=document.createDocumentFragment();
        items.forEach(item=>{const card=studentElement('div',null,'content-card');const title=studentElement('div',null,'content-card-title');title.appendChild(nameLink(item));
            const details=studentElement('div',null,'content-card-info');
            const currentYear=new Intl.DateTimeFormat('en-US',{timeZone:'Asia/Seoul',year:'numeric'}).format(new Date());
            const organizations=(item.assignments||[]).filter(assignment=>String(assignment.year)===currentYear)
                .map(assignment=>assignment.orgNm||assignment.orgId||'미지정');
            details.appendChild(studentElement('span','소속부서: '+(organizations.join(' · ')||'미지정'),'student-current-org'));
            for(const text of ['생년월일: '+(item.birthDate||''),'전화: '+(item.phone||'')])if(text)details.appendChild(studentElement('span',text));
card.append(title,details);cards.appendChild(card);});
        if(!items.length)cards.appendChild(studentElement('div','데이터가 없습니다.','content-empty'));list.replaceChildren(cards);
    }
    const pages=document.createDocumentFragment();
    function addPage(label,page){const button=studentElement('button',label,page===info.page?'active':'');button.type='button';if(page===info.page)button.setAttribute('aria-current','page');button.addEventListener('click',()=>loadStudentList(page));pages.appendChild(button);}
    if(info.prev)addPage('이전',info.startPage-1);
    for(let page=info.startPage;page<=info.endPage;page++)addPage(String(page),page);
    if(info.next)addPage('다음',info.endPage+1);
    results.querySelector('.pagination').replaceChildren(pages);
    results.querySelector('.pagination-total').textContent=info.totalRecordCount+'건';
    renderRecordPerPage(results, info, loadStudentList);
}
document.addEventListener('DOMContentLoaded',()=>{
    const results=document.getElementById('studentListResults');if(!results)return;
    document.getElementById('studentSearchForm').addEventListener('input',()=>document.getElementById('searchBirthTo')?.setCustomValidity(''));
    document.getElementById('studentSearchForm').addEventListener('submit',event=>{event.preventDefault();loadStudentList(1);});
    loadStudentList(Number(results.dataset.page)||1);
});
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.student-attendance-open').forEach(button => {
        const dialog = document.getElementById(button.getAttribute('aria-controls'));
        if (!dialog) return;
        button.addEventListener('click', () => dialog.showModal());
        dialog.querySelector('.student-attendance-close').addEventListener('click', () => dialog.close());
        dialog.addEventListener('close', () => button.focus());
    });
});
document.addEventListener('click', async event => {
    const button=event.target.closest('[data-student-excel]');
    if(!button)return;
    const form=document.getElementById('studentSearchForm');
    if(!form) return;
    const from=form.elements.searchBirthFrom, to=form.elements.searchBirthTo;
    if(to)to.setCustomValidity(from && from.value && to.value && from.value>to.value ? '생년월일 종료일은 시작일 이후로 선택하세요.' : '');
    if(!form.reportValidity())return;
    const buttons=Array.from(document.querySelectorAll('[data-student-excel]'));
    if(buttons.some(item=>item.disabled))return;
    const params=new URLSearchParams();
    for(const [name,value] of new FormData(form)) if(name.startsWith('search')||name==='sortField'||name==='sortDirection') params.append(name,value);
    buttons.forEach(item=>item.disabled=true);
    const hideSpinner=showScreenSpinner('검색 결과 전체를 엑셀로 내려받는 중...');
    try {
        const response=await fetch(contextPath+'/student/excel',{method:'POST',credentials:'same-origin',headers:{Accept:'application/vnd.ms-excel'},body:params});
        if(response.redirected||!response.ok||!response.headers.get('Content-Type')?.includes('application/vnd.ms-excel'))throw new Error();
        const url=URL.createObjectURL(await response.blob()), link=document.createElement('a');
        const now=new Date(), date=[now.getFullYear(),String(now.getMonth()+1).padStart(2,'0'),String(now.getDate()).padStart(2,'0')].join('');
        link.href=url; link.download='학생 목록_'+date+'_전체.xls'; link.hidden=true; document.body.appendChild(link); link.click(); link.remove();
        setTimeout(()=>URL.revokeObjectURL(url),60000);
    } catch(error) { alert('엑셀 파일을 내려받지 못했습니다. 검색 조건을 확인하고 다시 시도해 주세요.'); }
    finally { hideSpinner(); buttons.forEach(item=>item.disabled=false); }
});
document.addEventListener('DOMContentLoaded', () => {
    const button=document.getElementById('studentExcelUpload');
    const input=document.getElementById('studentExcelFile');
    if(!button || !input) return;
    button.addEventListener('click',()=>input.click());
    input.addEventListener('change',async()=>{
        const file=input.files[0]; if(!file)return;
        button.disabled=true;
        const hideSpinner=showScreenSpinner('학생정보를 업로드하는 중...');
        try {
            const form=new FormData(); form.append('file',file);
            const response=await fetch(contextPath+'/student/excelUpload',{method:'POST',credentials:'same-origin',headers:{Accept:'application/json'},body:form});
            if(response.redirected || response.status===401) throw new Error('로그인 후 다시 시도하세요.');
            const data=await response.json();
            if(!response.ok) throw new Error(data.message||'업로드에 실패했습니다.');
            alert(data.total+'건 중 '+data.inserted+'건을 등록했습니다.');
            loadStudentList(1);
        } catch(error) { alert(error.message||'업로드에 실패했습니다.'); }
        finally { hideSpinner(); button.disabled=false; input.value=''; }
    });
});
