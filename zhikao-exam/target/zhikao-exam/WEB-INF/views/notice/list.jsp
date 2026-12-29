<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <section class="page-banner">
        <h1>考试公告</h1>
        <p>及时了解期末考试安排、系统操作指南与考场纪律要求，请考生在参加考试前仔细阅读。</p>
    </section>

    <div class="filter-bar">
        <div class="state-tabs">
            <a class="${empty category ? 'active' : ''}" href="${ctx}/notice/list?keyword=${fn:escapeXml(fn:replace(keyword, ' ', '+'))}">全部</a>
            <a class="${category == '考试安排' ? 'active' : ''}" href="${ctx}/notice/list?category=${fn:escapeXml(fn:replace('考试安排', ' ', '+'))}">考试安排</a>
            <a class="${category == '系统公告' ? 'active' : ''}" href="${ctx}/notice/list?category=${fn:escapeXml(fn:replace('系统公告', ' ', '+'))}">系统公告</a>
            <a class="${category == '政策通知' ? 'active' : ''}" href="${ctx}/notice/list?category=${fn:escapeXml(fn:replace('政策通知', ' ', '+'))}">政策通知</a>
        </div>
        <span class="spacer"></span>
        <form method="get" action="${ctx}/notice/list" class="flex-center">
            <c:if test="${not empty category}"><input type="hidden" name="category" value="${fn:escapeXml(category)}"></c:if>
            <input class="input" type="text" name="keyword" placeholder="搜索公告标题或内容" value="${fn:escapeXml(keyword)}" style="width:220px">
            <button type="submit" class="btn btn-primary btn-sm">搜索</button>
        </form>
    </div>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="card empty">
                <div class="emoji">📭</div>
                <p>暂无符合条件的公告。</p>
                <a class="btn btn-outline" href="${ctx}/notice/list">查看全部公告</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="notice-list">
                <c:forEach items="${page.list}" var="n">
                    <article class="notice-card">
                        <div class="nc-cat">
                            <c:choose>
                                <c:when test="${n.category == '考试安排'}">🗓️</c:when>
                                <c:when test="${n.category == '政策通知'}">📜</c:when>
                                <c:otherwise>📢</c:otherwise>
                            </c:choose>
                        </div>
                        <div class="nc-body">
                            <h3>
                                <c:if test="${n.top == 1}"><span class="badge badge-orange">置顶</span></c:if>
                                <a href="${ctx}/notice/detail?id=${n.id}">${fn:escapeXml(n.title)}</a>
                            </h3>
                            <p class="nc-summary">${fn:escapeXml(fn:length(n.content) > 96 ? fn:substring(n.content, 0, 96).concat('…') : n.content)}</p>
                            <div class="nc-meta">
                                <span class="badge badge-blue">${n.category}</span>
                                <span>发布人：${fn:escapeXml(empty n.authorName ? '教务处' : n.authorName)}</span>
                                <span><fmt:formatDate value="${n.createTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                                <span>👁 ${n.views} 次浏览</span>
                            </div>
                        </div>
                        <a class="btn btn-outline btn-sm" href="${ctx}/notice/detail?id=${n.id}">查看详情</a>
                    </article>
                </c:forEach>
            </div>
            <div class="card mt-24">
                <%@ include file="../common/pager.jsp" %>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="../common/footer.jsp" %>
