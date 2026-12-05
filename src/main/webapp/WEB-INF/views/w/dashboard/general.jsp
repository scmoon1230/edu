<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>상황판</title>
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/dashboard.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script defer src="<c:url value='/js/dashboard.js' />"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
        <jsp:param name="pageTitle" value="상황판" />
    </jsp:include>
    <main id="mainContent" class="workspace dashboard" tabindex="-1">
        <h2>상황판</h2>
        <div class="dashboard-filter">
            <label for="dashboardYear">연도</label>
            <select id="dashboardYear" class="form-control" aria-label="조직 연도" disabled>
                <option>조회 중</option>
            </select>
        </div>
        <p id="dashboardStatus" role="status" aria-live="polite"></p>
        <div id="dashboardOrganizations" class="dashboard-organizations" aria-label="부서 조직"></div>
    </main>
</body>
</html>
