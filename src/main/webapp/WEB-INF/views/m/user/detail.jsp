<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>교사</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/user.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="교사 상세" />
	</jsp:include>



	<div class="detail-card">
		<!--
        <div class="detail-item">
            <div class="detail-label">교사 아이디</div>
            <div class="detail-value"><c:out value="${user.id}"/></div>
        </div>
		 -->
		<div class="detail-item">
			<div class="detail-label">로그인 아이디</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;">${user.loginId}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">이름</div>
			<div class="detail-value">${user.nm}</div>
		</div>
		        <div class="detail-item"><div class="detail-label">생년월일</div><div class="detail-value"><c:out value="${user.birth}" /></div></div>
        <div class="detail-item"><div class="detail-label">성별</div><div class="detail-value"><c:out value="${user.gender}" /></div></div>
        <div class="detail-item">
			<div class="detail-label">전화</div>
			<div class="detail-value">${user.phone}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">직급</div>
			<div class="detail-value">${user.rankNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">역할</div>
			<div class="detail-value">${user.roleNm}</div>
		</div>
        <div class="detail-item"><div class="detail-label">유형</div><div class="detail-value"><c:out value="${user.typeNm}" /></div></div>
		<div class="detail-item">
            <div class="detail-label">소속부서</div>
            <div class="detail-value">
                <c:choose>
                    <c:when test="${empty user.assignments}">미지정</c:when>
                    <c:otherwise>
                        <c:forEach var="assignment" items="${user.assignments}">
                            <div><c:choose>
                            		<c:when test="${empty assignment.year}">연도 미지정</c:when>
                            		<c:otherwise><c:out value="${assignment.year}" />년</c:otherwise>
                            	</c:choose>:
                                <c:out value="${empty assignment.orgNm ? assignment.orgId : assignment.orgNm}" />
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="detail-item detail-item-full">
			<div class="detail-label">특이사항</div>
			<div class="detail-value detail-comment">${user.comment}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="user"/>
                    <jsp:param name="attachmentKey" value="${user.id}"/>
                </jsp:include>
            </div>
        </div>
		<div class="detail-item">
            <div class="detail-label">승인여부</div>
            <div class="detail-value">${user.approveYn == 'Y' ? 'Y' : 'N'}</div>
        </div>
        <div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value">${user.useYn}</div>
		</div>
	<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${user.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${user.regUserNm} / ${user.regDate}</div>
		</div>
	</c:if>
	<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
	<c:if test="${not empty user.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${user.updUserNm} / ${user.updDate}</div>
		</div>
	</c:if>
	</c:if>
		<div class="btn-group">
            <c:if test="${user.approveYn eq 'N' and user.delYn ne 'Y' and (sessionScope.loginUser.roleCd eq 'MANAGER' or sessionScope.loginUser.roleCd eq 'ADMIN')}">
            	<button type="button" class="btn btn-primary" onclick="approveUser();">승인하기</button>
            </c:if>
			<c:if test="${sessionScope.loginUser.loginId == user.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
				<button type="button" class="btn btn-danger" onclick="deleteUser();">삭제</button>
				<button type="button" class="btn btn-secondary" onclick="goUserUpdate();">수정</button>
			</c:if>
			<button type="button" class="btn btn-primary" onclick="goUserList();">목록</button>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 5 : param.recordPerPage}' />">
		<input type="hidden" name="id" value="${user.id}">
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
</body>
</html>
