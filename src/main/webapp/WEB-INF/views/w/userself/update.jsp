<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>내 정보 수정</title>
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script src="<c:url value='/js/userself.js' />"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
        <jsp:param name="pageTitle" value="내 정보 수정" />
    </jsp:include>
    <main id="mainContent" class="workspace" tabindex="-1">
        <div class="content-header"><h2>내 정보 수정</h2></div>
        <c:if test="${param.saved == 'Y'}">
            <script>alert("내 정보를 저장했습니다.");</script>
        </c:if>
        <div class="form-card">
            <form id="userselfUpdateForm" method="post" action="<c:url value='/userself/doUpdate' />" data-async-submit="submitUserselfUpdate">
                <input type="hidden" name="userselfToken" value="<c:out value='${userselfToken}' />">
                <div class="form-group">
                    <label for="selfLoginId">로그인 ID</label>
                    <input id="selfLoginId" type="text" class="form-control" value="<c:out value='${userself.loginId}' />" readonly>
                </div>
                <div class="form-group">
                    <label for="selfNm">이름</label>
                    <input id="selfNm" type="text" class="form-control" value="<c:out value='${userself.nm}' />" readonly>
                </div>
                <div class="form-group">
                    <label for="loginPw">로그인 PW</label>
                    <input id="loginPw" name="loginPw" type="password" class="form-control" maxlength="50" autocomplete="new-password" aria-describedby="passwordHelp" placeholder="변경 시에만 입력하세요">
                    <small id="passwordHelp">비워 두면 기존 패스워드를 유지합니다.</small>
                </div>
                <div class="form-group">
                    <label for="phone">전화</label>
                    <input id="phone" name="phone" type="tel" class="form-control" maxlength="50" autocomplete="tel" value="<c:out value='${userself.phone}' />">
                </div>
                <div class="btn-group">
                    <button type="button" class="btn btn-primary" onclick="submitUserselfUpdate();">저장</button>
                    <a class="btn btn-secondary" href="<c:url value='${userselfHome}' />">돌아가기</a>
                </div>
            </form>
        </div>
    </main>
</body>
</html>