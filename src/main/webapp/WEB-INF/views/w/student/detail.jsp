<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>학생 상세</title>
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script src="<c:url value='/js/student.js' />"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
        <jsp:param name="pageTitle" value="학생 상세" />
    </jsp:include>
    <main id="mainContent" class="workspace" tabindex="-1">
        <div class="content-header"><h2>학생 상세</h2></div>
        <div id="studentRecord" class="detail-card" data-id="<c:out value='${student.id}' />">
		    <div class="detail-item">
		    	<div class="detail-label">학생명</div>
		    	<div class="detail-value"><c:out value="${student.nm}" /></div>
		    </div>
		    <div class="detail-item">
		    	<div class="detail-label">생년월일</div>
		    	<div class="detail-value"><c:out value="${student.birthDate}" /></div>
		    </div>
		    <div class="detail-item">
		    	<div class="detail-label">전화</div>
		    	<div class="detail-value"><c:out value="${student.phone}" /></div>
		    </div>
            <div class="detail-item">
            	<div class="detail-label">보호자 연락처</div>
            	<div class="detail-value"><c:out value="${student.guardian}" /></div>
            </div>
            <div class="detail-item">
            	<div class="detail-label">성별</div>
            	<div class="detail-value"><c:out value="${student.gender}" /></div>
            </div>
            <div class="detail-item">
            	<div class="detail-label">학교</div>
            	<div class="detail-value"><c:out value="${student.school}" /></div>
            </div>
		    <div class="detail-item">
		    	<div class="detail-label">주소</div>
		    	<div class="detail-value"><c:out value="${student.addr}" /></div>
		    </div>
		    <div class="detail-item">
		    <div class="detail-label">소속부서</div>
		    	<div class="detail-value">
		    		<c:choose>
                    <c:when test="${empty student.assignments}">미지정</c:when>
                    <c:otherwise>
                        <c:forEach var="group" items="${attendanceGroups}" varStatus="groupIndex">
                            <div class="student-attendance">
                                <button type="button" class="student-attendance-open" aria-haspopup="dialog" aria-controls="attendanceDialog${groupIndex.index}"><c:choose><c:when test="${empty group.year}">연도 미지정</c:when><c:otherwise><c:out value="${group.year}" />년</c:otherwise></c:choose>: <c:out value="${group.orgName}" /></button>
                                <dialog id="attendanceDialog${groupIndex.index}" class="student-attendance-dialog" aria-labelledby="attendanceTitle${groupIndex.index}">
                                    <div class="assignment-dialog-panel">
                                        <h2 id="attendanceTitle${groupIndex.index}"><c:out value="${group.year}" />년 <c:out value="${group.orgName}" /> 출석 결과</h2>
                                        <div class="student-attendance-days">
                                            <c:forEach var="entry" items="${group.days}">
                                                <div class="student-attendance-day"><span><c:out value="${entry.date}" /></span><span class="${entry.status eq '결석' ? 'student-attendance-absent' : ''}"><c:out value="${entry.status}" /></span><span class="student-attendance-comment"><c:out value="${entry.comment}" /></span></div>
                                            </c:forEach>
                                            <c:if test="${empty group.days}"><div>유효한 연도가 없어 출석 정보를 표시할 수 없습니다.</div></c:if>
                                        </div>
                                        <div class="btn-group"><button type="button" class="btn btn-secondary student-attendance-close">닫기</button></div>
                                    </div>
                                </dialog>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
		    	</div>
		    </div>
            <div class="detail-item">
            	<div class="detail-label">기도제목</div>
            	<div class="detail-value" style="white-space:pre-wrap;overflow-wrap:anywhere;"><c:out value="${student.topic}" /></div>
            </div>
		    <div class="detail-item">
		    	<div class="detail-label">특이사항</div>
		    	<div class="detail-value" style="white-space:pre-wrap;overflow-wrap:anywhere;"><c:out value="${student.comment}" /></div>
		    </div>
		    <div class="detail-item"><div class="detail-label">첨부파일</div><div class="detail-value">
		        <jsp:include page="/WEB-INF/views/comm/attachList.jsp">
		            <jsp:param name="attachmentMenu" value="student" />
		            <jsp:param name="attachmentKey" value="${student.id}" />
		            <jsp:param name="allowAttachmentDelete" value="false" />
		        </jsp:include>
		    </div></div>
		    <div class="detail-item">
		    	<div class="detail-label">사용여부</div>
		    	<div class="detail-value"><c:out value="${student.useYn}" /></div>
		    </div>
		    <div class="detail-item">
		    	<div class="detail-label">삭제여부</div>
		    	<div class="detail-value"><c:out value="${student.delYn}" /></div>
		    </div>
		    <div class="detail-item">
		    	<div class="detail-label">등록</div>
		    	<div class="detail-value"><c:out value="${student.regUserNm}" /> / <c:out value="${student.regDate}" /></div>
		    </div>
		    <c:if test="${not empty student.updUserId}">
		    	<div class="detail-item"><div class="detail-label">수정</div>
		    	<div class="detail-value"><c:out value="${student.updUserNm}" /> / <c:out value="${student.updDate}" /></div>
		    </div>
		    </c:if>
		    <div class="btn-group">
		    	<c:if test="${student.delYn != 'Y'}">
		    		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER'}">
		    			<button type="button" class="btn btn-danger" onclick="deleteStudent()">삭제</button>
		    		</c:if>
		    		<button type="button" class="btn btn-secondary" onclick="goStudentUpdate()">수정</button>
		    	</c:if>
		    	<button type="button" class="btn btn-primary" onclick="goStudentList()">목록</button>
		    </div>
		</div>
    </main>
</body>
</html>
