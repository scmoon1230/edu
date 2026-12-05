<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />

<!-- 상단 헤더 바 -->
<div class="header-container">
    <div class="header-left content-header">
        <h2><c:out value="${param.pageTitle}" /></h2>
        <jsp:include page="/WEB-INF/views/comm/screenMode.jsp">
            <jsp:param name="targetScreenMode" value="w" />
        </jsp:include>
    </div>
	<div class="header-right">
		<span class="header-user-info">
			<c:choose>
				<c:when test="${empty loginUser}">
					<a href="<c:url value='/login' />">로그인</a>
				</c:when>
				<c:otherwise>
					<a href="<c:url value='/userself/update' />" title="내 정보 수정"><b><c:out value="${loginUser.nm}" /></b></a>님
				</c:otherwise>
			</c:choose>
		</span>
		<button type="button" class="menu-toggle-btn" onclick="toggleMenu()">&#9776;</button>
	</div>
</div>

<!-- 배경 어둡게 처리하는 오버레이 -->
<div id="menuOverlay" class="menu-overlay" onclick="toggleMenu()"></div>

<!-- 우측 슬라이드 메뉴 드로어 -->
<div id="navDrawer" class="nav-drawer">
	<!-- 환영 메시지 및 메뉴 닫기 버튼 통합 상단 바 -->
	<div class="login-bar">
		<div class="welcome-msg">
			<c:choose>
				<c:when test="${empty loginUser}">
					<span>로그인이 필요합니다.</span>
				</c:when>
				<c:otherwise>
					<span><a href="<c:url value='/userself/update' />" title="내 정보 수정"><b><c:out value="${loginUser.nm}" /></b></a>님 환영합니다.</span>
				</c:otherwise>
			</c:choose>
		</div>
		<button type="button" class="drawer-close-btn" onclick="toggleMenu()">&times;</button>
	</div>

	<!-- 메뉴 링크 목록 -->
	<nav class="nav-menu">
		<a href="<c:url value='/board/list' />">게시판</a>
		<c:if test="${sessionScope.loginUser.rankCd eq 'TE' || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		</c:if>
			<a href="<c:url value='/attend/list' />">출석부</a>
			<a href="<c:url value='/studattend/list' />">출석기록</a>
			<a href="<c:url value='/student/list' />">학생</a>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<a href="<c:url value='/assign/list' />">편성</a>
			<a href="<c:url value='/user/list' />">교사</a>
			<a href="<c:url value='/org/list' />">부서</a>
			<a href="<c:url value='/dashboard/general' />">상황판</a>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<a href="<c:url value='/code/list' />">코드</a>
			<a href="<c:url value='/prprt/list' />">환경설정</a>
			<a href="<c:url value='/connect/list' />">접속이력</a>
		</c:if>
		</c:if>
	</nav>

	<!-- 최하단 로그인/로그아웃 버튼 영역 -->
	<div class="drawer-footer">
		<c:choose>
			<c:when test="${empty loginUser}">
				<a href="<c:url value='/login' />" class="btn-drawer-auth">로그인</a>
			</c:when>
			<c:otherwise>
				<a href="<c:url value='/logout' />" class="btn-drawer-auth">로그아웃</a>
			</c:otherwise>
		</c:choose>
	</div>
</div>

<script>
	function toggleMenu() {
		document.getElementById("navDrawer").classList.toggle("active");
		document.getElementById("menuOverlay").classList.toggle("active");
	}
</script>