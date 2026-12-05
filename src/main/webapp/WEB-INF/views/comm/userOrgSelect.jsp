<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<div class="form-group">
    <label for="orgLevel1">소속부서 1단계</label>
    <select id="orgLevel1" class="form-control" aria-describedby="userOrgStatus" disabled>
        <option value="">-- 부서 조회 중 --</option>
    </select>
</div>
<div class="form-group">
    <label for="orgLevel2">소속부서 2단계</label>
    <select id="orgLevel2" class="form-control" aria-describedby="userOrgStatus" disabled>
        <option value="">-- 1단계 부서를 먼저 선택하세요 --</option>
    </select>
</div>
<div class="form-group">
    <label for="orgLevel3">소속부서 3단계</label>
    <select id="orgLevel3" class="form-control" aria-describedby="userOrgStatus" disabled>
        <option value="">-- 2단계 부서를 먼저 선택하세요 --</option>
    </select>
    <p id="userOrgStatus" role="status" aria-live="polite"></p>
    <button type="button" id="userOrgRetry" class="btn btn-secondary" hidden>부서 다시 조회</button>
</div>
<input type="hidden" id="selectedOrgId" name="orgId" value="<c:out value='${empty organizationOwner ? user.orgId : organizationOwner.orgId}' />">
<div id="userOrgInitialPath" hidden>
    <c:forEach var="org" items="${empty organizationOwner ? user.orgPath : organizationOwner.orgPath}">
        <span data-id="<c:out value='${org.id}' />" data-nm="<c:out value='${empty org.nm ? org.id : org.nm}' />"></span>
    </c:forEach>
</div>
<script src="<c:url value='/js/org-select.js' />"></script>
