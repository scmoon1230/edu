<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>편성</title>
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/assign.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script defer src="<c:url value='/js/assign.js' />"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
        <jsp:param name="pageTitle" value="편성" />
    </jsp:include>
    <main id="mainContent" class="workspace assign-workspace" tabindex="-1">
        <h1 class="assign-page-title">편성</h1>
        <div class="assign-layout">
            <section class="assign-panel" aria-labelledby="assignTreeTitle">
                <h2 id="assignTreeTitle">부서 조직도</h2>
                <label for="assignYear">연도</label>
                <select id="assignYear" class="form-control"></select>
                <p id="assignTreeStatus" role="status" aria-live="polite"></p>
                <div id="assignTree" class="assign-tree"></div>
            </section>
            <section class="assign-panel" aria-labelledby="assignMembersTitle">
                <h2 id="assignMembersTitle">소속 구성원</h2>
                <p id="assignMembersStatus" role="status" aria-live="polite">왼쪽에서 부서를 선택하세요.</p>
                <div id="assignMembers" hidden>
                    <section aria-labelledby="assignUsersTitle"><h3 id="assignUsersTitle">교사</h3><ul id="assignUsers" class="assign-members"></ul></section>
                    <section aria-labelledby="assignStudentsTitle"><h3 id="assignStudentsTitle">학생</h3><ul id="assignStudents" class="assign-members"></ul></section>
                </div>
            </section>
        </div>
    </main>
</body>
</html>