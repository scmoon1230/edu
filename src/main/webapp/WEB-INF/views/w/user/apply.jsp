<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>교사 등록신청</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${applicationMode}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${applicationMode}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/user.js' />"></script>
	<c:if test="${param.error == 'duplicateId'}"><script>alert('이미 사용 중인 아이디입니다.');</script></c:if>
	<c:if test="${param.error == 'requiredLoginId'}"><script>alert('아이디를 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredLoginPw'}"><script>alert('패스워드를 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredNm'}"><script>alert('이름을 입력하세요.');</script></c:if>
<link rel="stylesheet" href="<c:url value='/css/${applicationMode}/login.css' />">
</head>
<body>

<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>교사 등록신청</h2>
	</div>

	<div class="form-card">
		<c:url var="applicationSaveUrl" value="/user/doApply" />
        <form method="post" enctype="multipart/form-data" id="userWriteForm" data-application-form="true" action="${applicationSaveUrl}">
            <input type="hidden" name="t" value="${applicationMode}">
            <input type="hidden" name="applicationToken" value="<c:out value='${applicationToken}' />">
            <div class="form-group">
				<label for="loginId">로그인 아이디</label>
				<div class="id-check-row">
					<input type="text" id="loginId" name="loginId" class="form-control" required oninput="resetIdCheck();" onblur="checkApplicationIdUnique();" maxlength="50">
					<button type="button" class="btn btn-secondary" onclick="checkApplicationIdUnique();">중복 확인</button>
				</div>
				<small id="idCheckMessage" aria-live="polite"></small>
			</div>
			<div class="form-group">
				<label for="loginPw">로그인 패스워드</label>
				<input type="password" id="loginPw" name="loginPw" class="form-control" required maxlength="50">
			</div>
			<div class="form-group">
				<label for="nm">이름</label>
				<input type="text" id="nm" name="nm" class="form-control" required maxlength="50">
			</div>
            <div class="form-group">
            	<label for="birth">생년월일</label>
            	<input type="date" id="birth" name="birth" class="form-control" value="<c:out value='${user.birthDate}' />">
            </div>
            <div class="form-group gender-field">
            	<label id="genderLabel">성별</label>
           		<div class="gender-options" role="radiogroup" aria-labelledby="genderLabel">
		    		<label><input type="radio" name="gender" value="남" ${empty user.gender || user.gender == '남' ? 'checked' : ''}> 남</label>
			    	<label><input type="radio" name="gender" value="여" ${user.gender == '여' ? 'checked' : ''}> 여</label>
				</div>
			</div>
            <div class="form-group">
				<label for="phone">전화</label>
				<input type="text" id="phone" name="phone" class="form-control" maxlength="50">
			</div>
            <div class="form-group">
                <label for="rankCd">직급</label>
				<select id="rankCd" name="rankCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_RANK'}">
							<option value="${code.cd}" ${code.cd == 'TE' ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<input type="hidden" id="roleCd" name="roleCd" value="USER">
            <input type="hidden" id="typeCd" name="typeCd" value="USER">
			<jsp:include page="/WEB-INF/views/comm/assignmentSelect.jsp" />
            <div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control"></textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="user"/>
                    <jsp:param name="attachmentKey" value="${user.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<input type="hidden" name="useYn" value="Y">
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitUserApplication();">신청</button>
				<button type="button" class="btn btn-secondary" onclick="cancelUserApplication();">취소</button>
			</div>
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchLoginId" value="${param.searchLoginId}">
		<input type="hidden" name="searchNm" value="${param.searchNm}">
		<input type="hidden" name="searchPhone" value="${param.searchPhone}">
		<input type="hidden" name="searchRankCd" value="${param.searchRankCd}">
		<input type="hidden" name="searchRoleCd" value="${param.searchRoleCd}">
		<input type="hidden" name="searchTypeCd" value="<c:out value='${param.searchTypeCd}' />">
        <input type="hidden" name="searchApproveYn" value="<c:out value='${param.searchApproveYn}' />">
        <input type="hidden" name="searchUseYn" value="${param.searchUseYn}">
		<input type="hidden" name="searchDelYn" value="${param.searchDelYn}">
	</form>
</main>
</body>
</html>
