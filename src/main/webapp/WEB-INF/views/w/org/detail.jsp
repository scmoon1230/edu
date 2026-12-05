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
		<h2>부서 상세</h2>
	</div>

	<div class="detail-card"><div class="detail-item"><div class="detail-label">연도</div><div class="detail-value"><c:out value='${org.year}' /></div></div>
		<div class="detail-item">
			<div class="detail-label">부서</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;"><c:out value="${org.id}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">명칭</div>
			<div class="detail-value"><c:out value="${org.nm}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">상위 부서</div>
			<div class="detail-value"><c:out value="${org.parentId}" /><c:if test="${not empty org.parentNm}"> (<c:out value="${org.parentNm}" />)</c:if></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">정렬 순서</div>
			<div class="detail-value"><c:out value="${org.sort}" /></div>
		</div>        <div class="detail-item">
            <div class="detail-label">설명</div>
            <div class="detail-value" style="white-space:pre-wrap;overflow-wrap:anywhere;"><c:out value="${org.comment}" /></div>
        </div>
		<div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value"><c:out value="${org.useYn}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value"><c:out value="${org.delYn}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value"><c:out value="${org.regUserNm}" /> / <c:out value="${org.regDate}" /></div>
		</div>
	<c:if test="${not empty org.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value"><c:out value="${org.updUserNm}" /> / <c:out value="${org.updDate}" /></div>
		</div>
	</c:if>
		<div class="btn-group">
			<c:if test="${sessionScope.loginUser.loginId == org.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
				<button type="button" class="btn btn-danger" onclick="deleteOrg();">삭제</button>
				<button type="button" class="btn btn-secondary" onclick="goOrgUpdate();">수정</button>
			</c:if>
			<button type="button" class="btn btn-primary" onclick="goOrgList();">목록</button>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="year" value="<c:out value='${org.year}' />"><input type="hidden" name="id" value="<c:out value='${param.id}' />">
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
