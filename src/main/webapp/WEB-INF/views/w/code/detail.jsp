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
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>코드 상세</h2>
	</div>

	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">그룹</div>
			<div class="detail-value">${code.grp}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">코드</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;">${code.cd}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">명칭</div>
			<div class="detail-value">${code.nm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">정렬 순서</div>
			<div class="detail-value">${code.sort}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value">${code.useYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${code.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${code.regUserNm} / ${code.regDate}</div>
		</div>
	<c:if test="${not empty code.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${code.updUserNm} / ${code.updDate}</div>
		</div>
	</c:if>
		<div class="btn-group">
			<c:if test="${sessionScope.loginUser.loginId == code.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
				<button type="button" class="btn btn-danger" onclick="deleteCode();">삭제</button>
				<button type="button" class="btn btn-secondary" onclick="goCodeUpdate();">수정</button>
			</c:if>
			<button type="button" class="btn btn-primary" onclick="goCodeList();">목록</button>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="cd" value="${param.cd}">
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
