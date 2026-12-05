<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>부서</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/org.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>부서 목록</h2>
		<div class="content-header-actions">
			<button type="button" class="btn btn-primary" onclick="createNextYearOrg(this)">내년부서생성</button>
			<a href="<c:url value='/org/write' />" class="btn-write">등록</a>
		</div>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" action="<c:url value='/org/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${orgSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${orgSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchYear">연도</label><select id="searchYear" name="searchYear" class="form-control">
                    <option value="">-- 전체 --</option>
                    <c:if test="${not empty orgSearch.searchYear and not orgYears.contains(orgSearch.searchYear)}">
                        <option value="<c:out value='${orgSearch.searchYear}' />" selected><c:out value="${orgSearch.searchYear}" /></option>
                    </c:if>
                    <c:forEach var="year" items="${orgYears}">
                        <c:if test="${not empty year}">
                            <option value="<c:out value='${year}' />" ${year eq orgSearch.searchYear ? 'selected' : ''}><c:out value="${year}" /></option>
                        </c:if>
                    </c:forEach>
                </select></div><div class="form-group"><label for="searchParentId">상위 부서</label>
				<input type="text" id="searchParentId" name="searchParentId" class="form-control" maxlength="50" value="<c:out value="${orgSearch.searchParentId}" />">
			</div>
			<div class="form-group">
				<label for="searchId">부서</label>
				<input type="text" id="searchId" name="searchId" class="form-control" value="<c:out value="${orgSearch.searchId}" />">
			</div>
			<div class="form-group">
				<label for="searchNm">명칭</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="<c:out value="${orgSearch.searchNm}" />">
			</div>
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${orgSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${orgSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${orgSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${orgSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goOrgList();">검색</button>
				<a href="<c:url value='/org/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div class="list-results" id="orgListResults" data-page="<c:out value='${orgSearch.page}' />">
    <p id="orgListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="부서 목록" tabindex="0">
    	<table class="list-table org-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <a href="<c:url value='/org/write' />" class="btn-write">등록</a>
        </div>
    </div>

</div>
</main>
</body>
</html>
