<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container" style="max-width:960px">
    <div class="breadcrumb">
        <a href="${ctx}/home">首页</a><span>/</span>
        <a href="${ctx}/notice/list">考试公告</a><span>/</span>
        <span>正文</span>
    </div>
    <article class="card article">
        <div class="art-cat">
            <span class="badge badge-blue">${notice.category}</span>
            <c:if test="${notice.top == 1}"><span class="badge badge-orange">置顶公告</span></c:if>
        </div>
        <h1>${fn:escapeXml(notice.title)}</h1>
        <div class="art-meta">
            <span>发布人：${fn:escapeXml(empty notice.authorName ? '教务处' : notice.authorName)}</span>
            <span>发布时间：<fmt:formatDate value="${notice.createTime}" pattern="yyyy-MM-dd HH:mm"/></span>
            <span>浏览次数：${notice.views} 次</span>
        </div>
        <div class="art-content">
            <c:forTokens items="${notice.content}" delims="&#10;" var="line">
                <c:if test="${not empty fn:trim(line)}"><p>${fn:escapeXml(line)}</p></c:if>
            </c:forTokens>
        </div>
        <div class="mt-24" style="display:flex;gap:12px;flex-wrap:wrap">
            <a class="btn btn-outline" href="${ctx}/notice/list">← 返回公告列表</a>
            <a class="btn btn-primary" href="${ctx}/exam/hall">前往考试大厅</a>
        </div>
    </article>
</main>
<%@ include file="../common/footer.jsp" %>
