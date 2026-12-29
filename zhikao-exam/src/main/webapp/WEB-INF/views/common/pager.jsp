<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:if test="${not empty page and page.total > 0}">
    <div class="pager">
        <c:choose>
            <c:when test="${page.hasPrev}">
                <a href="${baseUrl}${fn:contains(baseUrl, '?') ? '&' : '?'}page=${page.prevPage}">‹ 上一页</a>
            </c:when>
            <c:otherwise><span class="disabled">‹ 上一页</span></c:otherwise>
        </c:choose>
        <c:forEach begin="1" end="${page.totalPages}" var="p">
            <c:choose>
                <c:when test="${p == page.pageNum}"><span class="current">${p}</span></c:when>
                <c:otherwise>
                    <a href="${baseUrl}${fn:contains(baseUrl, '?') ? '&' : '?'}page=${p}">${p}</a>
                </c:otherwise>
            </c:choose>
        </c:forEach>
        <c:choose>
            <c:when test="${page.hasNext}">
                <a href="${baseUrl}${fn:contains(baseUrl, '?') ? '&' : '?'}page=${page.nextPage}">下一页 ›</a>
            </c:when>
            <c:otherwise><span class="disabled">下一页 ›</span></c:otherwise>
        </c:choose>
        <span class="info">共 ${page.total} 条 · 第 ${page.pageNum} / ${page.totalPages} 页</span>
    </div>
</c:if>
