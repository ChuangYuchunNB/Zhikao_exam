<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/notices">
        <select name="category">
            <option value="">全部分类</option>
            <option value="考试安排" ${category == '考试安排' ? 'selected' : ''}>考试安排</option>
            <option value="系统公告" ${category == '系统公告' ? 'selected' : ''}>系统公告</option>
            <option value="政策通知" ${category == '政策通知' ? 'selected' : ''}>政策通知</option>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>已发布</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>已隐藏</option>
        </select>
        <input class="input" type="text" name="keyword" placeholder="搜索公告标题或正文" value="${fn:escapeXml(keyword)}">
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/notices">重置</a>
        <span class="spacer"></span>
        <span class="page-info">共 ${page.total} 条公告</span>
        <button type="button" class="btn btn-accent btn-sm" data-modal="notice">＋ 发布公告</button>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>公告标题</th>
                <th>分类</th>
                <th>置顶</th>
                <th>浏览</th>
                <th>状态</th>
                <th>发布人</th>
                <th>发布时间</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="n">
                <tr>
                    <td class="cell-sub">#${n.id}</td>
                    <td>
                        <div class="cell-strong" style="max-width:360px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap" title="${fn:escapeXml(n.title)}">${fn:escapeXml(n.title)}</div>
                    </td>
                    <td><span class="badge badge-blue">${n.category}</span></td>
                    <td><c:choose><c:when test="${n.top == 1}"><span class="badge badge-orange">置顶</span></c:when><c:otherwise><span class="muted">—</span></c:otherwise></c:choose></td>
                    <td class="cell-sub">${n.views}</td>
                    <td><c:choose><c:when test="${n.status == 1}"><span class="badge badge-green">已发布</span></c:when><c:otherwise><span class="badge badge-gray">已隐藏</span></c:otherwise></c:choose></td>
                    <td class="cell-sub">${fn:escapeXml(empty n.authorName ? '教务处' : n.authorName)}</td>
                    <td class="cell-sub"><fmt:formatDate value="${n.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                    <td>
                        <div class="actions">
                            <button type="button" class="btn btn-outline btn-xs" data-modal="notice" data-id="${n.id}"
                                    data-title="${fn:escapeXml(n.title)}" data-category="${n.category}"
                                    data-content="${fn:escapeXml(n.content)}" data-top="${n.top}" data-status="${n.status}">编辑</button>
                            <form method="post" action="${ctx}/admin/notices" data-confirm="确定删除公告「${fn:escapeXml(n.title)}」吗？删除后无法恢复。">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${n.id}">
                                <input type="hidden" name="page" value="${page.pageNum}">
                                <button type="submit" class="btn btn-danger-ghost btn-xs">删除</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty page.list}">
                <tr><td colspan="9"><div class="empty"><div class="emoji">📢</div><p>暂无公告，点击“发布公告”发布第一条通知。</p></div></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="common/admin_pager.jsp" %>
</div>

<!-- 发布 / 编辑公告弹窗 -->
<dialog class="modal wide" id="noticeDialog">
    <form method="post" action="${ctx}/admin/notices">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="">
        <input type="hidden" name="page" value="${page.pageNum}">
        <div class="modal-head">
            <h3 class="modal-title">发布公告</h3>
            <button type="button" class="modal-x" data-close>×</button>
        </div>
        <div class="modal-body">
            <div class="form-group">
                <label>公告标题<span class="req">*</span></label>
                <input type="text" name="title" maxlength="120" placeholder="请输入公告标题（4~120 字）" required>
            </div>
            <div class="form-row cols3">
                <div class="form-group">
                    <label>公告分类<span class="req">*</span></label>
                    <select name="category">
                        <option value="考试安排">考试安排</option>
                        <option value="系统公告">系统公告</option>
                        <option value="政策通知">政策通知</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>是否置顶</label>
                    <select name="top">
                        <option value="0">不置顶</option>
                        <option value="1">置顶显示</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>发布状态</label>
                    <select name="status">
                        <option value="1">发布（前台可见）</option>
                        <option value="0">隐藏（仅后台可见）</option>
                    </select>
                </div>
            </div>
            <div class="form-group">
                <label>公告正文<span class="req">*</span></label>
                <textarea name="content" rows="9" maxlength="20000" placeholder="请输入公告正文，支持换行分段，前台将按段落展示" required></textarea>
                <div class="hint">正文不少于 10 个字符；换行将在前台详情页自动分段显示</div>
            </div>
        </div>
        <div class="modal-foot">
            <button type="button" class="btn btn-ghost" data-close>取消</button>
            <button type="submit" class="btn btn-primary">保存公告</button>
        </div>
    </form>
</dialog>

<%@ include file="common/admin_footer.jsp" %>
