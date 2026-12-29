<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <div class="uc-layout">
        <%@ include file="../common/user_sidebar.jsp" %>
        <div class="uc-main">
            <div class="uc-head flex-between" style="align-items:flex-start">
                <div>
                    <h2>站内消息</h2>
                    <p>新考试发布、成绩公布与试卷提交等提醒都会在这里通知你，当前有 ${unreadCount} 条未读消息</p>
                </div>
                <c:if test="${unreadCount > 0}">
                    <form method="post" action="${ctx}/notification/read">
                        <button type="submit" class="btn btn-outline btn-sm">✓ 全部标为已读</button>
                    </form>
                </c:if>
            </div>

            <c:choose>
                <c:when test="${empty page.list}">
                    <div class="card empty">
                        <div class="emoji">🔔</div>
                        <p>暂时没有任何站内消息。</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="notice-list">
                        <c:forEach items="${page.list}" var="n">
                            <article class="notice-card" style="${n.isRead == 0 ? 'border-left:4px solid var(--primary)' : ''}">
                                <div class="nc-cat" style="${n.isRead == 0 ? 'background:var(--accent-soft)' : 'background:#f1f4fb'}">${n.typeIcon}</div>
                                <div class="nc-body">
                                    <h3>
                                        <c:if test="${n.isRead == 0}"><span class="badge badge-red">未读</span></c:if>
                                        ${fn:escapeXml(n.title)}
                                        <span class="badge ${n.type == 'EXAM' ? 'badge-blue' : (n.type == 'GRADE' ? 'badge-orange' : 'badge-gray')}">${n.typeName}</span>
                                    </h3>
                                    <p class="nc-summary">${fn:escapeXml(n.content)}</p>
                                    <div class="nc-meta">
                                        <span>🕐 <fmt:formatDate value="${n.createTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                                    </div>
                                </div>
                                <div style="display:flex;flex-direction:column;gap:8px;flex-shrink:0">
                                    <c:if test="${not empty n.link}">
                                        <form method="post" action="${ctx}/notification/read">
                                            <input type="hidden" name="id" value="${n.id}">
                                            <input type="hidden" name="to" value="${fn:escapeXml(n.link)}">
                                            <button type="submit" class="btn btn-primary btn-xs">查看详情 →</button>
                                        </form>
                                    </c:if>
                                    <form method="post" action="${ctx}/notification/delete" data-confirm="确定删除这条消息吗？">
                                        <input type="hidden" name="id" value="${n.id}">
                                        <button type="submit" class="btn btn-danger-ghost btn-xs">删除</button>
                                    </form>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                    <div class="card">
                        <%@ include file="../common/pager.jsp" %>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>
<%@ include file="../common/footer.jsp" %>
