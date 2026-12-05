<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>




<script>
	const contextPath = '${pageContext.request.contextPath}';
	var contextSubPath = '${sessionScope.loginUser.contextSubPath}';
	var recordPerPageOptions = [<c:forEach items="${recordPerPageOptions}" var="size" varStatus="status"><c:if test="${not status.first}">,</c:if><c:out value="${size}" /></c:forEach>];
</script>
<script type="text/javascript" src="<c:url value='/js/common.js' />"></script>


