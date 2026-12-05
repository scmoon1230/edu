<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>부서</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/org.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>부서 등록</h2>
	</div>

	<div class="form-card">
		<form id="orgWriteForm" data-async-submit="submitOrgWrite"><div class="form-group"><label for="year">연도</label><input type="text" id="year" name="year" class="form-control" maxlength="50" required></div>
			<div class="form-group">
				<label for="id">부서</label>
				<input type="text" id="id" name="id" maxlength="50" class="form-control" placeholder="부서를 입력하세요" required>
			</div>
			<div class="form-group">
				<label for="nm">명칭</label>
				<input type="text" id="nm" name="nm" maxlength="50" required class="form-control" placeholder="부서 명칭을 입력하세요">
			</div>
			<div class="form-group">
				<label for="parentId">상위 부서</label>
				<input type="text" id="parentId" name="parentId" class="form-control" maxlength="50" placeholder="최상위 부서는 비워 두세요">
			</div>
			<div class="form-group">
				<label for="sort">정렬 순서</label>
				<input type="number" id="sort" name="sort" min="-2147483648" max="2147483647" class="form-control" placeholder="숫자로 입력하세요">
			</div>            <div class="form-group">
                <label for="comment">설명</label>
                <textarea id="comment" name="comment" class="form-control" rows="5"></textarea>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control"><option value="Y">Y</option><option value="N">N</option></select>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitOrgWrite();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelOrgWrite();">취소</button>
			</div>
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchYear" value="<c:out value='${param.searchYear}' />"><input type="hidden" name="searchParentId" value="<c:out value='${param.searchParentId}' />">
		<input type="hidden" name="searchId" value="<c:out value="${param.searchId}" />">
		<input type="hidden" name="searchNm" value="<c:out value="${param.searchNm}" />">
		<input type="hidden" name="searchSort" value="<c:out value="${param.searchSort}" />">
		<input type="hidden" name="searchUseYn" value="<c:out value="${param.searchUseYn}" />">
		<input type="hidden" name="searchDelYn" value="<c:out value="${param.searchDelYn}" />">
	</form>
</main>
</body>
</html>