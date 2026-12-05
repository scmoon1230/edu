<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<form class="screen-mode-form" action="<c:url value='/screenMode' />" method="post">
    <input type="hidden" name="screenMode" value="<c:out value='${param.targetScreenMode}' />">
    <input type="hidden" name="returnPath" value="<c:out value='${empty requestScope["jakarta.servlet.forward.request_uri"] ? pageContext.request.requestURI : requestScope["jakarta.servlet.forward.request_uri"]}' />">
    <c:forEach var="entry" items="${paramValues}">
        <c:if test="${fn:startsWith(entry.key, 'search') || entry.key == 'id' || entry.key == 'grp' || entry.key == 'cd' || entry.key == 'page' || entry.key == 'orderBy'}">
            <c:forEach var="value" items="${entry.value}">
                <input type="hidden" name="return.<c:out value='${entry.key}' />" value="<c:out value='${value}' />">
            </c:forEach>
        </c:if>
    </c:forEach>
	<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
	    <button type="submit" class="screen-mode-button">${param.targetScreenMode == 'm' ? 'M' : 'W'}</button>
	</c:if>
</form>