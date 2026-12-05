async function submitUserselfUpdate() {
    const form=document.getElementById('userselfUpdateForm');
    if(form.dataset.submitting==='true') return;
    for(const name of ['loginPw','phone']) {
        const input=form.elements[name];
        if(Array.from(input.value).length>50) { alert('비밀번호와 전화번호는 각각 50자 이내로 입력하세요.'); input.focus(); return; }
    }
    const password=form.elements.loginPw;
    if(password.value && !password.value.trim()) { alert('비밀번호를 공백만으로 설정할 수 없습니다.'); password.focus(); return; }
    if(!form.reportValidity()) return;
    form.action=contextPath+'/userself/doUpdate';
    await saveFormAsync(form);
}