<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>학생 수정</title>
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script src="<c:url value='/js/student.js' />"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
        <jsp:param name="pageTitle" value="학생 수정" />
    </jsp:include>
    <main id="mainContent" class="workspace" tabindex="-1">
        <div class="content-header"><h2>학생 수정</h2></div><div class="form-card">
    <form id="studentForm" method="post" enctype="multipart/form-data" data-mode="update" data-async-submit="submitStudentForm">
        <input type="hidden" name="id" value="<c:out value='${student.id}' />">
        <div class="form-group">
        	<label for="nm">학생명</label>
        	<input id="nm" name="nm" class="form-control" maxlength="50" required value="<c:out value='${student.nm}' />">
        </div>
        <div class="form-group">
        	<label for="birth">생년월일</label>
        	<input type="date" id="birth" name="birth" class="form-control" required value="<c:out value='${student.birthDate}' />">
        </div>
        <div class="form-group">
        	<label for="phone">전화</label
        	><input id="phone" name="phone" class="form-control" maxlength="50" value="<c:out value='${student.phone}' />">
        </div>
        <div class="form-group">
        	<label for="guardian">보호자 연락처</label>
        	<input id="guardian" name="guardian" class="form-control" maxlength="50" value="<c:out value='${student.guardian}' />">
        </div>
        <div class="form-group gender-field">
        	<label id="genderLabel">성별</label>
        	<div class="gender-options" role="radiogroup" aria-labelledby="genderLabel">
			    <label><input type="radio" name="gender" value="남" ${empty student.gender || student.gender == '남' ? 'checked' : ''}> 남</label>
			    <label><input type="radio" name="gender" value="여" ${student.gender == '여' ? 'checked' : ''}> 여</label>
			</div>
		</div>
        <div class="form-group">
        	<label for="school">학교</label>
        	<input id="school" name="school" class="form-control" maxlength="50" value="<c:out value='${student.school}' />">
        </div>
        <div class="form-group">
        	<label for="addr">주소</label>
        	<input id="addr" name="addr" class="form-control" maxlength="50" value="<c:out value='${student.addr}' />">
        </div>
        <jsp:include page="/WEB-INF/views/comm/assignmentSelect.jsp" />
        <div class="form-group">
        	<label for="topic">기도제목</label>
        	<textarea id="topic" name="topic" class="form-control" rows="5"><c:out value="${student.topic}" /></textarea>
        </div>
        <div class="form-group">
        	<label for="comment">특이사항</label>
        	<textarea id="comment" name="comment" class="form-control" rows="5"><c:out value="${student.comment}" /></textarea>
        </div>
        <div class="form-group" style="grid-column:1 / -1;">
            <label for="files">첨부파일</label>
            <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
            <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
            <jsp:include page="/WEB-INF/views/comm/attachList.jsp">
                <jsp:param name="attachmentMenu" value="student" />
                <jsp:param name="attachmentKey" value="${student.id}" />
                <jsp:param name="allowAttachmentDelete" value="true" />
            </jsp:include>
        </div>
        <div class="form-group">
        	<label for="useYn">사용여부</label>
        	<select id="useYn" name="useYn" class="form-control">
        		<option value="Y" ${student.useYn != 'N' ? 'selected' : ''}>Y</option>
        		<option value="N" ${student.useYn == 'N' ? 'selected' : ''}>N</option>
        	</select>
        </div>
        <div class="btn-group">
        	<button type="button" class="btn btn-primary" onclick="submitStudentForm()">저장</button>
        	<button type="button" class="btn btn-secondary" onclick="cancelStudentForm()">취소</button>
        </div>
    </form>
</div>
    </main>
</body>
</html>
