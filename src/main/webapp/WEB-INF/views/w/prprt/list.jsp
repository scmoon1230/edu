<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>환경설정</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/prprt.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>환경설정 목록</h2>
		<div class="content-header-actions"><a href="<c:url value='/prprt/write' />" class="btn-write">등록</a></div>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" action="<c:url value='/prprt/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${prprtSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${prprtSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchPrprtKey">설정 키</label>
				<input type="text" id="searchPrprtKey" name="searchPrprtKey" class="form-control" value="<c:out value='${prprtSearch.searchPrprtKey}' />">
			</div>
			<div class="form-group">
				<label for="searchPrprtValue">설정값</label>
				<input type="text" id="searchPrprtValue" name="searchPrprtValue" class="form-control" value="<c:out value='${prprtSearch.searchPrprtValue}' />">
			</div>            <div class="form-group">
                <label for="searchDefaultValue">기본값</label>
                <input type="text" id="searchDefaultValue" name="searchDefaultValue" class="form-control" value="<c:out value='${prprtSearch.searchDefaultValue}' />">
            </div>
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${prprtSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${prprtSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${prprtSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${prprtSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goPrprtList();">검색</button>
				<a href="<c:url value='/prprt/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div class="list-results" id="prprtListResults" data-page="<c:out value='${prprtSearch.page}' />">
    <p id="prprtListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="환경설정 목록" tabindex="0">
    	<table class="list-table code-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <a href="<c:url value='/prprt/write' />" class="btn-write">등록</a>
        </div>
    </div>

</div>
</main>
</body>
</html>
