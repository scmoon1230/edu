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
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>환경설정 상세</h2>
	</div>

	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">설정 키</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;"><c:out value='${prprt.prprtKey}' /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">설정값</div>
			<div class="detail-value"><c:out value='${prprt.prprtValue}' /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">기본값</div>
			<div class="detail-value"><c:out value='${prprt.defaultValue}' /></div>
		</div>        <div class="detail-item">
            <div class="detail-label">설명</div>
            <div class="detail-value" style="white-space: pre-wrap; overflow-wrap: anywhere;"><c:out value="${prprt.comment}" /></div>
        </div>
		<div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value"><c:out value='${prprt.useYn}' /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value"><c:out value='${prprt.delYn}' /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value"><c:out value='${prprt.regUserNm}' /> / <c:out value='${prprt.regDate}' /></div>
		</div>
	<c:if test="${not empty prprt.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value"><c:out value='${prprt.updUserNm}' /> / <c:out value='${prprt.updDate}' /></div>
		</div>
	</c:if>
		<div class="btn-group">
			<c:if test="${sessionScope.loginUser.loginId == prprt.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
				<button type="button" class="btn btn-danger" onclick="deletePrprt();">삭제</button>
				<button type="button" class="btn btn-secondary" onclick="goPrprtUpdate();">수정</button>
			</c:if>
			<button type="button" class="btn btn-primary" onclick="goPrprtList();">목록</button>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="prprtKey" value="<c:out value='${param.prprtKey}' />">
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
