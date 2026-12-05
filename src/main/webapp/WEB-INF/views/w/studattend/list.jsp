<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>출석기록</title>
<link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
<link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
<style>
.attendance-report-search { display:flex; align-items:center; gap:8px; margin-bottom:16px; }
.attendance-report-search select { width:auto; }
body.attendance-report-page { display:flex; flex-direction:column; height:100vh; height:100dvh; overflow:hidden; }
.attendance-report-page .attendance-report-main { display:flex; flex-direction:column; flex:1 1 0; min-height:0; min-width:0; overflow:hidden; }
.attendance-report-main > .content-header, .attendance-report-search { flex-shrink:0; }
.attendance-report-wrap { flex:1 1 0; min-height:0; min-width:0; overflow:auto; max-width:100%; overscroll-behavior:contain; }
.attendance-report thead th { position:sticky; top:0; z-index:2; }
.attendance-report thead th:first-child { z-index:3; }
.attendance-report { border-collapse:collapse; width:max-content; min-width:100%; background:#fff; }
.attendance-report th,.attendance-report td { border:1px solid #e0e6ef; text-align:center; white-space:nowrap; padding:8px; }
.attendance-report th { background:#f8fafc; }
.attendance-report th:first-child,.attendance-report td:first-child { position:sticky; left:0; z-index:1; background:#fff; min-width:90px; }
.attendance-report th:first-child { z-index:2; background:#f8fafc; }
.attendance-report .absent { color:#b91c1c; font-weight:bold; }
</style>
<jsp:include page="/WEB-INF/views/common.jsp" />
</head>
<body class="attendance-report-page">
<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp"><jsp:param name="pageTitle" value="출석기록" /></jsp:include>
<main id="mainContent" class="workspace list-workspace attendance-report-main" tabindex="-1">
<div class="content-header"><h2>출석기록</h2><div class="content-header-actions"><button type="button" class="btn-excel" id="attendanceExcel" aria-label="검색 결과 전체 엑셀 다운로드" title="검색 결과 전체를 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button></div></div>
<form class="attendance-report-search" method="get" action="<c:url value='/studattend/list' />">
<label for="attendanceYear">연도</label>
<select id="attendanceYear" class="form-control" name="year" onchange="this.form.submit()">
<c:forEach var="year" items="${years}"><option value="<c:out value='${year}' />" ${year eq selectedYear ? 'selected' : ''}><c:out value="${year}" />년</option></c:forEach>
</select><noscript><button type="submit">조회</button></noscript>
</form>
<div class="attendance-report-wrap" role="region" aria-label="연간 출석기록" tabindex="0">
	<table class="attendance-report">
		<thead>
			<tr><th scope="col">학생이름</th><th scope="col">연도</th><th scope="col">소속부서</th>
				<c:forEach var="sunday" items="${sundays}"><th scope="col"><c:out value="${fn:replace(fn:substring(sunday, 5, 10), '-', '/')}" /></th></c:forEach>
			</tr>
		</thead>
		<tbody>
			<c:forEach var="row" items="${attendanceRows}">
				<tr><th scope="row"><c:out value="${row.name}" /></th><td><c:out value="${selectedYear}" /></td><td><c:out value="${row.organizations}" /></td>
					<c:forEach var="status" items="${row.statuses}"><td class="${status eq '결석' ? 'absent' : ''}"><c:out value="${status}" /></td></c:forEach>
				</tr>
			</c:forEach>
			<c:if test="${empty attendanceRows}"><tr><td colspan="56">조회할 학생이 없습니다.</td></tr></c:if>
		</tbody>
	</table>
</div>
</main>
<script src="<c:url value='/js/studattend.js' />"></script>
</body>
</html>