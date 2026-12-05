<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>접속이력</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/connect.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>접속이력 상세</h2>
	</div>

	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">URL</div>
			<div class="detail-value" style="font-weight: bold;">/${connect.typeCd}${connect.path}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">교사</div>
			<div class="detail-value">${connect.userNm} (${connect.userId})</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">접속일시</div>
			<div class="detail-value">${connect.date}</div>
		</div>
		<div class="btn-group">
			<button type="button" class="btn btn-primary" onclick="goConnectList();">목록</button>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="seq" value="${connect.seq}">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchPath" value="${param.searchPath}">
		<input type="hidden" name="searchUserId" value="${param.searchUserId}">
		<input type="hidden" name="searchDate" value="${param.searchDate}">
	</form>
</main>
</body>
</html>
