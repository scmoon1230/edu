<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>교사</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/user.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>교사 목록</h2>
        <span class="menu-attachment-summary">첨부파일 <fmt:formatNumber value="${menuAttachmentSummary.fileCount}"/>개 / <fmt:formatNumber value="${menuAttachmentSummary.totalKb / 1024.0}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false"/> MB</span>
		<div class="content-header-actions"><a href="<c:url value='/user/write' />" class="btn-write">등록</a></div>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" action="<c:url value='/user/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${userSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${userSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchNm">이름</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="${userSearch.searchNm}">
			</div>
			<div class="form-group">
				<label for="searchLoginId">로그인 아이디</label>
				<input type="text" id="searchLoginId" name="searchLoginId" class="form-control" value="${userSearch.searchLoginId}">
			</div>
			<!--
			<div class="form-group">
				<label for="searchPhone">전화</label>
				<input type="text" id="searchPhone" name="searchPhone" class="form-control" value="${userSearch.searchPhone}">
			</div>
			<div class="form-group">
				<label for="searchRankCd">직급</label>
				<select id="searchRankCd" name="searchRankCd" class="form-control">
					<option value="">-- 전체 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_RANK'}">
							<option value="${code.cd}" ${code.cd == userSearch.searchRankCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			 -->
			<div class="form-group">
				<label for="searchRoleCd">역할</label>
				<select id="searchRoleCd" name="searchRoleCd" class="form-control">
					<option value="">-- 전체 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_ROLE'}">
							<option value="${code.cd}" ${code.cd == userSearch.searchRoleCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
            <div class="form-group">
                <label for="searchTypeCd">유형</label>
                <select id="searchTypeCd" name="searchTypeCd" class="form-control">
                    <option value="">-- 전체 --</option>
                    <c:forEach var="code" items="${globalCodeList}">
                        <c:if test="${code.grp == 'USER_TYPE'}">
                            <option value="<c:out value='${code.cd}' />" ${code.cd == userSearch.searchTypeCd ? 'selected' : ''}><c:out value="${code.nm}" /></option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
                <label for="searchApproveYn">승인여부</label>
                <select id="searchApproveYn" name="searchApproveYn" class="form-control">
                    <option value="">-- 전체 --</option>
                    <option value="Y" ${userSearch.searchApproveYn == 'Y' ? 'selected' : ''}>Y</option>
                    <option value="N" ${userSearch.searchApproveYn == 'N' ? 'selected' : ''}>N</option>
                </select>
            </div>
            <div class="form-group">
                <label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${userSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${userSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${userSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${userSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goUserList();">검색</button>
				<a href="<c:url value='/user/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div class="list-results" id="userListResults" data-page="<c:out value='${userSearch.page}' />">
    <p id="userListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="교사 목록" tabindex="0">
    	<table class="list-table user-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <a href="<c:url value='/user/write' />" class="btn-write">등록</a>
        </div>
    </div>

</div>
</main>
</body>
</html>
