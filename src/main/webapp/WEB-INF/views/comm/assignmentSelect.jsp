<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<div class="form-group" id="assignmentPicker">
    <label>소속부서</label>
    <div id="assignmentSelected" aria-live="polite"></div>
    <button type="button" class="btn btn-secondary" id="assignmentOpen">부서 선택</button>
    <div id="assignmentInputs"></div>
    <div id="assignmentInitial" hidden>
        <c:forEach var="a" items="${empty organizationOwner ? user.assignments : organizationOwner.assignments}">
            <span data-year="<c:out value='${a.year}' />" data-id="<c:out value='${a.orgId}' />" data-name="<c:out value='${empty a.orgNm ? a.orgId : a.orgNm}' />"></span>
        </c:forEach>
    </div>
</div>
<div id="assignmentDialog" class="assignment-dialog" role="dialog" aria-modal="true" aria-labelledby="assignmentTitle" hidden>
    <div class="assignment-dialog-panel">
        <h2 id="assignmentTitle">부서 선택</h2>
        <label for="assignmentYearSelect">연도</label>
        <select id="assignmentYearSelect" class="form-control"></select>
        <p id="assignmentStatus" role="status" aria-live="polite"></p>
        <button type="button" id="assignmentRetry" class="btn btn-secondary" hidden>다시 조회</button>
        <div id="assignmentTree" class="assignment-tree"></div>
        <div class="btn-group">
            <button type="button" class="btn btn-primary" id="assignmentConfirm">확인</button>
            <button type="button" class="btn btn-secondary" id="assignmentCancel">취소</button>
        </div>
    </div>
</div>
<script src="<c:url value='/js/assignment-select.js' />"></script>