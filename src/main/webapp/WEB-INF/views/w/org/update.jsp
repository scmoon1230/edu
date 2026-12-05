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
		<h2>부서 수정</h2>
	</div>

	<div class="form-card">
		<form id="orgUpdateForm" data-async-submit="submitOrgUpdate"><div class="form-group"><label>연도</label><input type="text" class="form-control" value="<c:out value='${org.year}' />" disabled><input type="hidden" name="year" value="<c:out value='${org.year}' />"></div>
			<div class="form-group">
				<label for="id">부서</label>
				<input type="text" class="form-control" value="<c:out value="${org.id}" />" disabled>
			</div>
			<div class="form-group">
				<label for="nm">명칭</label>
				<input type="text" id="nm" name="nm" maxlength="50" class="form-control" value="<c:out value="${org.nm}" />" required>
			</div>
			<div class="form-group">
				<label for="parentId">상위 부서</label>
				<input type="text" id="parentId" name="parentId" class="form-control" maxlength="50" value="<c:out value="${org.parentId}" />">
			</div>
			<div class="form-group">
				<label for="sort">정렬 순서</label>
				<input type="number" id="sort" name="sort" min="-2147483648" max="2147483647" class="form-control" value="<c:out value="${org.sort}" />">
			</div>            <div class="form-group">
                <label for="comment">설명</label>
                <textarea id="comment" name="comment" class="form-control" rows="5"><c:out value="${org.comment}" /></textarea>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${org.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${org.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitOrgUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelOrgUpdate();">취소</button>
			</div>
			<input type="hidden" name="id" value="<c:out value="${org.id}" />">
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