<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<!-- 모바일 화면 반응형 필수 태그 -->
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title><jsp:include page="/WEB-INF/views/comm/systemTitle.jsp" /></title>
	<link rel="stylesheet" href="<c:url value='/css/${contextSubPath}/login.css' />">
</head>
<body class="login-page">

	<div class="login-card">
		<h2 class="login-title">로그인</h2>

		<!-- 로그인 실패 메세지 -->
		<c:if test="${not empty errorMessage}">
			<span id="loginErrorMessage" hidden><c:out value="${errorMessage}" /></span>
			<script>alert(document.getElementById("loginErrorMessage").textContent);</script>
		</c:if>

		<form action="<c:url value='/login' />" method="post">
			<input type="hidden" id="contextSubPath" name="contextSubPath" value="w">
			<div class="form-group">
				<label for="loginId">아이디</label>
				<input type="text" id="loginId" name="loginId" class="form-input" placeholder="아이디를 입력하세요" required autocomplete="username">
			</div>

			<div class="form-group">
				<label for="loginPw">패스워드</label>
				<input type="password" id="loginPw" name="loginPw" class="form-input" placeholder="패스워드를 입력하세요" required autocomplete="current-password">
			</div>

			<button type="submit" class="btn-primary">로그인</button>
		</form>
<c:url var="applicationUrl" value="/user/apply"><c:param name="t" value="m" /></c:url>
<a class="login-apply" href="<c:out value='${applicationUrl}' />">등록신청</a>
<a class="login-switch" href="<c:url value='/login'><c:param name='t' value='w'/></c:url>">PC화면</a>
	</div>

	<script>
		document.getElementById('contextSubPath').value = '${contextSubPath}';
	</script>
</body>
</html>