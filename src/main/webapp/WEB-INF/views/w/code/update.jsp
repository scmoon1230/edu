<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>코드</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/code.js' />"></script>
	<c:if test="${param.error == 'requiredGrp'}"><script>alert('코드 그룹을 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredCd'}"><script>alert('코드를 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>코드 수정</h2>
	</div>

	<div class="form-card">
		<form id="codeUpdateForm" data-async-submit="submitCodeUpdate">
			<div class="form-group">
				<label for="grp">그룹</label>
				<input type="text" class="form-control" value="${code.grp}" disabled>
			</div>
			<div class="form-group">
				<label for="cd">코드</label>
				<input type="text" class="form-control" value="${code.cd}" disabled>
			</div>
			<div class="form-group">
				<label for="nm">명칭</label>
				<input type="text" id="nm" name="nm" class="form-control" value="${code.nm}" required>
			</div>
			<div class="form-group">
				<label for="sort">정렬 순서</label>
				<input type="number" id="sort" name="sort" class="form-control" value="${code.sort}">
			</div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${code.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${code.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitCodeUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelCodeUpdate();">취소</button>
			</div>

			<input type="hidden" name="grp" value="${code.grp}">
			<input type="hidden" name="cd" value="${code.cd}">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchGrp" value="${param.searchGrp}">
		<input type="hidden" name="searchCd" value="${param.searchCd}">
		<input type="hidden" name="searchNm" value="${param.searchNm}">
		<input type="hidden" name="searchSort" value="${param.searchSort}">
		<input type="hidden" name="searchUseYn" value="${param.searchUseYn}">
		<input type="hidden" name="searchDelYn" value="${param.searchDelYn}">
	</form>
</main>
</body>
</html>