<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/exams">
        <select name="subjectId">
            <option value="">全部科目</option>
            <c:forEach items="${subjects}" var="s">
                <option value="${s.id}" ${subjectId == s.id ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
            </c:forEach>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>草稿</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>已发布</option>
            <option value="2" ${status == 2 ? 'selected' : ''}>已结束</option>
        </select>
        <input class="input" type="text" name="keyword" placeholder="搜索考试名称" value="${fn:escapeXml(keyword)}">
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/exams">重置</a>
        <span class="spacer"></span>
        <span class="page-info">共 ${page.total} 场考试</span>
        <a class="btn btn-accent btn-sm" href="${ctx}/admin/exam/edit">＋ 新建考试与组卷</a>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>考试名称</th>
                <th>科目</th>
                <th>状态</th>
                <th>考试时间窗口</th>
                <th>时长</th>
                <th>总分 / 及格 / 切屏上限</th>
                <th>题数 / 参考</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="e">
                <tr>
                    <td class="cell-sub">#${e.id}</td>
                    <td>
                        <div class="cell-strong">${fn:escapeXml(e.title)}</div>
                        <div class="cell-sub">创建于 <fmt:formatDate value="${e.createTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                    </td>
                    <td class="cell-sub">${e.subjectIcon} ${fn:escapeXml(e.subjectName)}</td>
                    <td>
                        <c:choose>
                            <c:when test="${e.status == 0}"><span class="badge badge-gray">草稿</span></c:when>
                            <c:when test="${e.state == 'ongoing'}"><span class="badge badge-green">已发布 · 进行中</span></c:when>
                            <c:when test="${e.state == 'upcoming'}"><span class="badge badge-orange">已发布 · 未开始</span></c:when>
                            <c:when test="${e.state == 'ended' and e.status == 1}"><span class="badge badge-warn">已过截止时间</span></c:when>
                            <c:otherwise><span class="badge badge-blue">已结束</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="cell-sub">
                        <fmt:formatDate value="${e.startTime}" pattern="yyyy-MM-dd HH:mm"/><br>
                        ~ <fmt:formatDate value="${e.endTime}" pattern="yyyy-MM-dd HH:mm"/>
                    </td>
                    <td>${e.durationMin} 分钟</td>
                    <td class="cell-sub">${e.totalScore} / ${e.passScore} 分 · 切屏 ${e.switchLimit} 次</td>
                    <td class="cell-sub">${e.questionCount} 题 / ${e.recordCount} 人</td>
                    <td>
                        <div class="actions">
                            <c:if test="${e.status == 0}">
                                <a class="btn btn-outline btn-xs" href="${ctx}/admin/exam/edit?id=${e.id}">编辑组卷</a>
                                <form method="post" action="${ctx}/admin/exams" data-confirm="确定发布《${fn:escapeXml(e.title)}》吗？发布后学生即可在考试大厅看到并参加，试卷将不可再修改。">
                                    <input type="hidden" name="action" value="publish">
                                    <input type="hidden" name="id" value="${e.id}">
                                    <input type="hidden" name="page" value="${page.pageNum}">
                                    <button type="submit" class="btn btn-primary btn-xs">发布</button>
                                </form>
                                <form method="post" action="${ctx}/admin/exams" data-confirm="确定删除草稿考试《${fn:escapeXml(e.title)}》吗？">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${e.id}">
                                    <input type="hidden" name="page" value="${page.pageNum}">
                                    <button type="submit" class="btn btn-danger-ghost btn-xs">删除</button>
                                </form>
                            </c:if>
                            <c:if test="${e.status == 1}">
                                <form method="post" action="${ctx}/admin/exams" data-confirm="确定结束《${fn:escapeXml(e.title)}》吗？结束后进行中的答卷将由系统统一收卷，且无法恢复。">
                                    <input type="hidden" name="action" value="finish">
                                    <input type="hidden" name="id" value="${e.id}">
                                    <input type="hidden" name="page" value="${page.pageNum}">
                                    <button type="submit" class="btn btn-danger-ghost btn-xs">结束考试</button>
                                </form>
                            </c:if>
                            <c:if test="${e.status != 0}">
                                <a class="btn btn-ghost btn-xs" href="${ctx}/admin/records?examId=${e.id}">查看成绩</a>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty page.list}">
                <tr><td colspan="9"><div class="empty"><div class="emoji">🗂️</div><p>暂无考试，点击右上角“新建考试与组卷”开始创建第一场考试。</p></div></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="common/admin_pager.jsp" %>
</div>

<%@ include file="common/admin_footer.jsp" %>
