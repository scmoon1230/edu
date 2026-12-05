<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>게시판</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/board.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>게시글 상세</h2>
	</div>

	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">제목</div>
			<div class="detail-value" style="font-weight: bold;">${board.title}</div>
		</div>
		<div class="detail-item detail-item-full">
			<div class="detail-label">내용</div>
			<div class="detail-content">${board.content}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="board"/>
                    <jsp:param name="attachmentKey" value="${board.id}"/>
                </jsp:include>
            </div>
        </div>
		<div class="detail-item">
			<div class="detail-label">번호</div>
			<div class="detail-value">${board.id}</div>
		</div>
	<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${board.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${board.regUserNm} / ${board.regDate}</div>
		</div>
	</c:if>
	<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
	<c:if test="${not empty board.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${board.updUserNm} / ${board.updDate}</div>
		</div>
	</c:if>
	</c:if>
		<div class="btn-group">
			<c:if test="${sessionScope.loginUser.loginId == board.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
				<button type="button" class="btn btn-danger" onclick="deleteBoard();">삭제</button>
				<button type="button" class="btn btn-secondary" onclick="goBoardUpdate();">수정</button>
			</c:if>
			<button type="button" class="btn btn-primary" onclick="goBoardList();">목록</button>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="id" value="${board.id}">
		<input type="hidden" name="page"          value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchId"      value="${param.searchId}">
		<input type="hidden" name="searchTitle"   value="${param.searchTitle}">
		<input type="hidden" name="searchContent" value="${param.searchContent}">
		<input type="hidden" name="searchDelYn"   value="${param.searchDelYn}">
	</form>
</main>
</body>
</html>
