document.addEventListener('DOMContentLoaded',()=>{
    const button=document.getElementById('attendanceExcel');
    if(!button)return;
    button.addEventListener('click',async()=>{
        if(button.disabled)return;
        button.disabled=true;
        const hideSpinner=showScreenSpinner('검색 결과 전체를 엑셀로 내려받는 중...');
        try {
            const params=new URLSearchParams({year:document.getElementById('attendanceYear').value});
            const response=await fetch(contextPath+'/studattend/excel',{method:'POST',credentials:'same-origin',headers:{Accept:'application/vnd.ms-excel'},body:params});
            if(response.redirected||!response.ok||!response.headers.get('Content-Type')?.includes('application/vnd.ms-excel'))throw new Error();
            const url=URL.createObjectURL(await response.blob()),link=document.createElement('a');
            const now=new Date(),date=[now.getFullYear(),String(now.getMonth()+1).padStart(2,'0'),String(now.getDate()).padStart(2,'0')].join('');
            link.href=url;link.download='출석기록_'+date+'_전체.xls';link.hidden=true;document.body.appendChild(link);link.click();link.remove();
            setTimeout(()=>URL.revokeObjectURL(url),60000);
        } catch(error) { alert('엑셀 파일을 내려받지 못했습니다. 다시 시도해 주세요.'); }
        finally { hideSpinner();button.disabled=false; }
    });
});