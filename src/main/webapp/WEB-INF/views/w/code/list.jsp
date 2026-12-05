<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>코드</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/code.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>코드 목록</h2>
        <span class="menu-attachment-summary">첨부파일 <fmt:formatNumber value="${menuAttachmentSummary.fileCount}"/>개 / <fmt:formatNumber value="${menuAttachmentSummary.totalKb / 1024.0}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false"/> MB</span>
		<div class="content-header-actions"><a href="<c:url value='/code/write' />" class="btn-write">등록</a></div>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" action="<c:url value='/code/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${codeSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${codeSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchGrp">그룹</label>
				<select id="searchGrp" name="searchGrp" class="form-control">
					<option value="">-- 전체 --</option>
					<c:forEach var="codeGrp" items="${globalCodeGrpList}">
						<option value="${codeGrp.grp}" ${codeGrp.grp == codeSearch.searchGrp ? 'selected' : ''}>${codeGrp.grp}</option>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="searchCd">코드</label>
				<input type="text" id="searchCd" name="searchCd" class="form-control" value="${codeSearch.searchCd}">
			</div>
			<div class="form-group">
				<label for="searchNm">명칭</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="${codeSearch.searchNm}">
			</div>
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${codeSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${codeSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${codeSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${codeSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goCodeList();">검색</button>
				<a href="<c:url value='/code/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div class="list-results" id="codeListResults" data-page="<c:out value='${codeSearch.page}' />">
    <p id="codeListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="코드 목록" tabindex="0">
    	<table class="list-table code-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <a href="<c:url value='/code/write' />" class="btn-write">등록</a>
        </div>
    </div>

</div>
</main>
</body>
</html>
