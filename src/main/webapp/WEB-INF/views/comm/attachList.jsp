<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<section class="attachment-panel" aria-label="첨부파일 목록">
    <div class="attachment-heading">
        <strong>개수 <span class="attachment-count">${fn:length(attachments)}</span>
            <c:if test="${not empty attachments && param.allowAttachmentDelete != 'true'}">
                <c:set var="attachmentTotalKb" value="${0}"/>
                <c:forEach var="sizeAttachment" items="${attachments}">
                    <c:set var="attachmentTotalKb" value="${attachmentTotalKb + (empty sizeAttachment.fileSize ? 0 : sizeAttachment.fileSize)}"/>
                </c:forEach>
                크기 <span class="attachment-count"><fmt:formatNumber value="${attachmentTotalKb / 1024.0}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false"/> MB</span>
            </c:if>
        </strong>
        <c:if test="${fn:length(attachments) > 1 && param.allowAttachmentDelete != 'true'}">
            <button type="button" class="attachment-download attachment-download-all" onclick="downloadAllAttachments(this);">전체 다운로드</button>
        </c:if>
        <c:if test="${param.allowAttachmentDelete == 'true' && not empty attachments}">
            <span class="attachment-hint">삭제할 파일을 선택한 뒤 저장하세요.</span>
        </c:if>
    </div>
    <c:if test="${empty attachments}">
        <div class="attachment-empty">첨부된 파일이 없습니다.</div>
    </c:if>
    <p class="attachment-download-status" role="status" aria-live="polite" hidden></p>
    <ul class="attachment-list">
        <c:forEach var="attachment" items="${attachments}">
            <c:url var="downloadUrl" value="/attach/file">
                <c:param name="menu" value="${param.attachmentMenu}"/><c:param name="key" value="${param.attachmentKey}"/>
                <c:param name="subKey" value="${param.attachmentSubKey}"/>
                <c:param name="id" value="${attachment.id}"/>
            </c:url>
            <li class="attachment-row">
                <div class="attachment-file">
                    <span class="attachment-type" aria-hidden="true">${attachment.image ? 'IMG' : 'FILE'}</span>
                    <a class="attachment-name" href="<c:out value='${downloadUrl}'/>"><c:out value="${attachment.orgFileNm}"/></a>
                    <c:if test="${param.allowAttachmentDelete != 'true'}">
                        <span class="attachment-size">(<fmt:formatNumber value="${(empty attachment.fileSize ? 0 : attachment.fileSize) / 1024.0}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false"/> MB)</span>
                    </c:if>
                </div>
                <div class="attachment-actions">
                    <c:if test="${param.allowAttachmentDelete != 'true'}">
                        <a class="attachment-download" href="<c:out value='${downloadUrl}'/>"
                       aria-label="<c:out value='${attachment.orgFileNm}'/> 다운로드">
                        <span aria-hidden="true">↓</span> 다운로드
                    </a>
                    </c:if>
                    <c:if test="${param.allowAttachmentDelete == 'true'}">
                        <label class="attachment-delete">
                            <input type="checkbox" name="deleteAttachIds" value="<c:out value='${attachment.id}'/>"
                                   aria-label="<c:out value='${attachment.orgFileNm}'/> 삭제 선택">
                            <span class="attachment-delete-default">삭제선택</span>
                            <span class="attachment-delete-selected">삭제예정</span>
                        </label>
                    </c:if>
                </div>
            </li>
        </c:forEach>
    </ul>
    <c:if test="${param.allowAttachmentDelete != 'true'}">
    <div class="attachment-images">
        <c:forEach var="attachment" items="${attachments}">
            <c:if test="${attachment.image}">
                <c:url var="previewUrl" value="/attach/file">
                    <c:param name="menu" value="${param.attachmentMenu}"/><c:param name="key" value="${param.attachmentKey}"/>
                    <c:param name="subKey" value="${param.attachmentSubKey}"/>
                    <c:param name="id" value="${attachment.id}"/>
                    <c:param name="preview" value="true"/>
                </c:url>
                <figure class="attachment-preview">
                    <img src="<c:out value='${previewUrl}'/>" alt="<c:out value='${attachment.orgFileNm}'/>" loading="lazy" role="button" tabindex="0" aria-label="<c:out value='${attachment.orgFileNm}'/> 확대 보기">
                    <figcaption><c:out value="${attachment.orgFileNm}"/></figcaption>
                </figure>
            </c:if>
        </c:forEach>
    </div>
    </c:if>
</section>
