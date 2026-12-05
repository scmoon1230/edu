<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:forEach var="prprt" items="${globalPrprtList}">
	<c:if test="${prprt.prprtKey eq 'SYSTEM_TITLE'}">
		<c:out value="${empty fn:trim(prprt.prprtValue) ? prprt.defaultValue : prprt.prprtValue}" />
	</c:if>
</c:forEach>