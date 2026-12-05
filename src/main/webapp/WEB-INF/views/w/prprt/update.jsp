<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>환경설정</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/prprt.js' />"></script>
	<c:if test="${param.error == 'requiredPrprtKey'}"><script>alert('설정 키를 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>환경설정 수정</h2>
	</div>

	<div class="form-card">
		<form id="prprtUpdateForm" data-async-submit="submitPrprtUpdate">
			<div class="form-group">
				<label for="prprtKey">설정 키</label>
				<input type="text" class="form-control" value="<c:out value='${prprt.prprtKey}' />" disabled>
			</div>
			<div class="form-group">
				<label for="prprtValue">설정값</label>
				<input type="text" id="prprtValue" name="prprtValue" class="form-control" maxlength="50" value="<c:out value='${prprt.prprtValue}' />">
			</div>
			<div class="form-group">
				<label for="defaultValue">기본값</label>
				<input type="text" id="defaultValue" name="defaultValue" class="form-control" maxlength="50" value="<c:out value='${prprt.defaultValue}' />">
			</div>            <div class="form-group">
                <label for="comment">설명</label>
                <textarea id="comment" name="comment" class="form-control" rows="5" placeholder="환경설정 설명을 입력하세요"><c:out value="${prprt.comment}" /></textarea>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${prprt.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${prprt.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitPrprtUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelPrprtUpdate();">취소</button>
			</div>

			<input type="hidden" name="prprtKey" value="<c:out value='${prprt.prprtKey}' />">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="<c:out value='${empty param.page ? 1 : param.page}' />">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchPrprtKey" value="<c:out value='${param.searchPrprtKey}' />">
		<input type="hidden" name="searchPrprtValue" value="<c:out value='${param.searchPrprtValue}' />">
		<input type="hidden" name="searchDefaultValue" value="<c:out value='${param.searchDefaultValue}' />">
		<input type="hidden" name="searchUseYn" value="<c:out value='${param.searchUseYn}' />">
		<input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
	</form>
</main>
</body>
</html>