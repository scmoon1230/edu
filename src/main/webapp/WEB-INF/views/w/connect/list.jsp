<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>접속이력</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/connect.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">

	<div class="content-header">
		<h2>접속이력 목록</h2>
        <span class="menu-attachment-summary">첨부파일 <fmt:formatNumber value="${menuAttachmentSummary.fileCount}"/>개 / <fmt:formatNumber value="${menuAttachmentSummary.totalKb / 1024.0}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false"/> MB</span>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" action="<c:url value='/connect/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${connectSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${connectSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchPath">URL</label>
				<input type="text" id="searchPath" name="searchPath" class="form-control" value="${connectSearch.searchPath}">
			</div>
			<div class="form-group">
				<label for="searchUserId">교사 ID</label>
				<input type="text" id="searchUserId" name="searchUserId" class="form-control" value="${connectSearch.searchUserId}">
			</div>
			<div class="form-group">
				<label for="searchDate">접속일시</label>
				<input type="text" id="searchDate" name="searchDate" class="form-control" value="${connectSearch.searchDate}" placeholder="YYYYMMDD">
			</div>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goConnectList();">검색</button>
				<a href="<c:url value='/connect/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div class="list-results" id="connectListResults" data-page="<c:out value='${connectSearch.page}' />">
    <p id="connectListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="접속이력 목록" tabindex="0">
    	<table class="list-table connect-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-spacer" aria-hidden="true"></div>
    </div>

</div>
</main>
</body>
</html>
