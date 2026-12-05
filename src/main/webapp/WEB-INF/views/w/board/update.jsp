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
	<c:if test="${param.error == 'requiredTitle'}"><script>alert('제목을 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header">
		<h2>게시글 수정</h2>
	</div>
	<div class="form-card">
		<form method="post" enctype="multipart/form-data" id="boardUpdateForm" data-async-submit="submitBoardUpdate">
			<div class="form-group">
				<label for="title">제목</label>
				<input type="text" id="title" name="title" class="form-control" value="<c:out value='${board.title}'/>" required>
			</div>
			<div class="form-group">
				<label for="content">내용</label>
				<textarea id="content" name="content" rows="8" class="form-control"><c:out value="${board.content}"/></textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 파일을 다시 선택해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="board"/>
                    <jsp:param name="attachmentKey" value="${board.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitBoardUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelBoardUpdate();">취소</button>
			</div>

			<input type="hidden" name="id" value="${board.id}">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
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