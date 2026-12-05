<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
	<title>출석</title>
	<link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<style>
		.attend-search-fields { display: flex; align-items: center; gap: 12px; overflow-x: auto; padding-bottom: 6px; }
		.attend-search-fields > .form-group { display: flex; flex: 0 0 auto; align-items: center; gap: 6px; margin: 0; }
		.attend-search-fields > .form-group > label { margin: 0; white-space: nowrap; }
		.attend-search-fields > .form-group > .form-control { width: auto; min-width: 0; }
		.attend-table { min-width: 0; table-layout: fixed; }
		.attend-table th, .attend-table td { padding: 6px 8px; }
		.attend-table th:nth-child(1) { width: 7%; }
		.attend-table th:nth-child(2) { width: 15%; }
		.attend-table th:nth-child(3) { width: 8%; }
		.attend-table th:nth-child(4) { width: 70%; }
		textarea.attend-comment { display: block; box-sizing: border-box; min-height: 75px; height: 75px; width: 100%; max-width: 100%; }
	</style>
	<jsp:include page="/WEB-INF/views/common.jsp" />
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
	<jsp:param name="pageTitle" value="출석" /></jsp:include>
	<main id="mainContent" class="workspace" tabindex="-1">
	<form method="get" action="<c:url value='/attend/list' />">
		<div class="search-fields attend-search-fields">
			<div class="form-group">
				<label for="attendYear">연도</label>
				<select class="form-control" id="attendYear" name="year" onchange="this.form.elements.orgId.value='';this.form.elements.day.value='';this.form.submit()">
					<c:forEach var="year" items="${years}">
						<option value="<c:out value='${year}' />" ${year eq selectedYear ? 'selected' : ''}><c:out value="${year}" /></option>
					</c:forEach>
				</select>
			</div>
			<div class="form-group"><label for="attendOrg">반</label>
				<select class="form-control" id="attendOrg" name="orgId" onchange="this.form.submit()">
					<c:if test="${empty classes}"><option value="">소속된 반이 없습니다</option></c:if>
					<c:forEach var="org" items="${classes}">
						<option value="<c:out value='${org.id}' />" ${org.id eq selectedOrgId ? 'selected' : ''}><c:out value="${org.nm}" /></option>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="attendDay">일자</label>
				<input class="form-control" type="date" id="attendDay" name="day" value="<c:out value='${selectedDay}' />" min="<c:out value='${selectedYear}' />-01-01" max="<c:out value='${selectedYear}' />-12-31" required onchange="if(this.checkValidity()) this.form.submit()">
			</div>
		</div>
		<noscript><button type="submit">조회</button></noscript>
	</form>
	<c:if test="${saved}"><script>alert("저장하였습니다.");</script></c:if>
	<c:if test="${invalidSaveDay}"><script>alert("일요일 출석만 저장할 수 있습니다.");</script></c:if>
		<form method="post" action="<c:url value='/attend/save' />">
			<input type="hidden" name="year" value="<c:out value='${selectedYear}' />">
			<input type="hidden" name="orgId" value="<c:out value='${selectedOrgId}' />">
			<input type="hidden" name="day" value="<c:out value='${selectedDay}' />">
			<div class="content-list list-table-wrap">
				<table class="list-table attend-table">
					<thead>
						<tr><th scope="col">번호</th>
							<th scope="col">이름</th>
							<th scope="col">출석</th>
							<th scope="col">특이사항</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="student" items="${students}" varStatus="status">
							<tr><td><c:out value="${status.count}" /></td><td><c:out value="${student.nm}" /></td>
								<td><input type="checkbox" name="attend_<c:out value='${student.id}' />" value="Y" ${student.attendYn eq 'Y' ? 'checked' : ''} aria-label="<c:out value='${student.nm}' /> 출석"></td>
								<td><textarea class="form-control attend-comment" name="comment_<c:out value='${student.id}' />" rows="2" aria-label="<c:out value='${student.nm}' /> 특이사항"><c:out value="${student.comment}" /></textarea></td>
							</tr>
						</c:forEach>
						<c:if test="${empty students}"><tr><td colspan="4">조회된 학생이 없습니다.</td></tr></c:if>
					</tbody>
				</table>
			</div>
			<c:if test="${not empty students}">
				<div class="pagination-footer"><span></span><div></div><div class="pagination-actions">
					<button type="submit" class="btn btn-primary">저장</button></div>
				</div>
			</c:if>
		</form>
	</main>
</body>
</html>