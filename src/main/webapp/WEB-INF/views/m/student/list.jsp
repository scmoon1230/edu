<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>학생</title>
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script src="<c:url value='/js/student.js' />"></script>
</head>
<body>
    <jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
        <jsp:param name="pageTitle" value="학생 목록" />
    </jsp:include>
    <main id="mainContent" class="student-workspace" tabindex="-1">
        <details class="search-panel">
    <summary class="search-toggle">검색 조건</summary>
    <div class="form-card search-panel-body">
        <form id="studentSearchForm" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="page" value="<c:out value='${studentSearch.page}' />">
            <input type="hidden" name="sortField" value="<c:out value='${studentSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${studentSearch.sortDirection}' />">
            <div class="search-fields">
                <div class="form-group">
                	<label for="searchNm">학생명</label>
                	<input id="searchNm" name="searchNm" class="form-control" maxlength="50" value="<c:out value='${studentSearch.searchNm}' />">
                </div>
                <div class="form-group">
                	<label for="searchPhone">전화</label>
                	<input id="searchPhone" name="searchPhone" class="form-control" maxlength="50" value="<c:out value='${studentSearch.searchPhone}' />">
                </div>
                <!--
                <div class="form-group">
                	<label for="searchBirthFrom">생년월일</label>
                    <div class="student-date-range">
                        <input type="date" id="searchBirthFrom" name="searchBirthFrom" class="form-control" aria-label="생년월일 검색 시작일" value="<c:out value='${studentSearch.searchBirthFrom}' />">
                        <span aria-hidden="true">~</span>
                        <input type="date" id="searchBirthTo" name="searchBirthTo" class="form-control" aria-label="생년월일 검색 종료일" value="<c:out value='${studentSearch.searchBirthTo}' />">
                    </div>
                </div>
                <div class="form-group">
                	<label for="searchUseYn">사용여부</label>
                	<select id="searchUseYn" name="searchUseYn" class="form-control">
                		<option value="">전체</option>
                		<option value="Y" ${studentSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
                		<option value="N" ${studentSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
                	</select>
                </div>
                <div class="form-group">
                	<label for="searchDelYn">삭제여부</label>
                	<select id="searchDelYn" name="searchDelYn" class="form-control">
	                	<option value="">전체</option>
	                	<option value="N" ${studentSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
	                	<option value="Y" ${studentSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
                	</select>
               	</div>
                 -->
            </div>
            <div class="btn-group"><button type="submit" class="btn btn-primary">검색</button><a href="<c:url value='/student/list' />" class="btn btn-secondary">초기화</a></div>
        </form>
    </div>
</details>
<div id="studentListResults" data-page="<c:out value='${studentSearch.page}' />">
    <p id="studentListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
		<span class="pagination-total"></span>
		<div class="pagination"></div>
		<div class="pagination-actions">
			<button type="button" class="btn-write" onclick="goStudentWrite()">등록</button>
		</div>
	</div>
</div>
    </main>
</body>
</html>
