<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="admin-card">
    <div class="admin-toolbar">
        <span class="muted">科目用于题库分类、考试归属与考试大厅筛选；科目下存在题目或考试时不允许删除。</span>
        <span class="spacer"></span>
        <span class="page-info">共 ${fn:length(subjects)} 个科目</span>
        <button type="button" class="btn btn-accent btn-sm" data-modal="subject">＋ 新增科目</button>
    </div>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>图标</th>
                <th>科目名称</th>
                <th>科目简介</th>
                <th>题目数量</th>
                <th>排序</th>
                <th>状态</th>
                <th>创建时间</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${subjects}" var="s">
                <tr>
                    <td class="cell-sub">#${s.id}</td>
                    <td style="font-size:22px">${s.icon}</td>
                    <td class="cell-strong">${fn:escapeXml(s.name)}</td>
                    <td class="cell-sub" style="max-width:280px">${fn:escapeXml(s.description)}</td>
                    <td><span class="badge badge-blue">${s.questionCount} 题</span></td>
                    <td>${s.sortOrder}</td>
                    <td>
                        <c:choose>
                            <c:when test="${s.status == 1}"><span class="badge badge-green">启用</span></c:when>
                            <c:otherwise><span class="badge badge-gray">停用</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="cell-sub"><fmt:formatDate value="${s.createTime}" pattern="yyyy-MM-dd"/></td>
                    <td>
                        <div class="actions">
                            <button type="button" class="btn btn-outline btn-xs" data-modal="subject"
                                    data-id="${s.id}" data-name="${fn:escapeXml(s.name)}" data-icon="${fn:escapeXml(s.icon)}"
                                    data-description="${fn:escapeXml(s.description)}" data-sort="${s.sortOrder}"
                                    data-status="${s.status}">编辑</button>
                            <form method="post" action="${ctx}/admin/subjects" data-confirm="${s.status == 1 ? '确定停用该科目吗？停用后组卷与考试大厅筛选将不再显示该科目。' : '确定重新启用该科目吗？'}">
                                <input type="hidden" name="action" value="toggle">
                                <input type="hidden" name="id" value="${s.id}">
                                <button type="submit" class="btn btn-xs ${s.status == 1 ? 'btn-danger-ghost' : 'btn-success-ghost'}">${s.status == 1 ? '停用' : '启用'}</button>
                            </form>
                            <form method="post" action="${ctx}/admin/subjects" data-confirm="确定删除科目「${fn:escapeXml(s.name)}」吗？若科目下存在题目或考试将无法删除。">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${s.id}">
                                <button type="submit" class="btn btn-danger-ghost btn-xs">删除</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<!-- 新增 / 编辑科目弹窗 -->
<dialog class="modal" id="subjectDialog">
    <form method="post" action="${ctx}/admin/subjects">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="">
        <div class="modal-head">
            <h3 class="modal-title">新增科目</h3>
            <button type="button" class="modal-x" data-close>×</button>
        </div>
        <div class="modal-body">
            <div class="form-row">
                <div class="form-group">
                    <label>科目名称<span class="req">*</span></label>
                    <input type="text" name="name" maxlength="40" placeholder="如：软件工程" required>
                </div>
                <div class="form-group">
                    <label>科目图标</label>
                    <input type="text" name="icon" maxlength="8" placeholder="填写一个 Emoji，如 📘">
                    <div class="hint">从 Emoji 中复制一个填入即可，默认 📘</div>
                </div>
            </div>
            <div class="form-group">
                <label>科目简介</label>
                <textarea name="description" rows="2" maxlength="200" placeholder="简要描述该科目的考试范围与知识点"></textarea>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>排序值</label>
                    <input type="number" name="sortOrder" min="0" max="999" value="0">
                    <div class="hint">数值越小越靠前</div>
                </div>
                <div class="form-group">
                    <label>状态</label>
                    <select name="status">
                        <option value="1">启用</option>
                        <option value="0">停用</option>
                    </select>
                </div>
            </div>
        </div>
        <div class="modal-foot">
            <button type="button" class="btn btn-ghost" data-close>取消</button>
            <button type="submit" class="btn btn-primary">保存科目</button>
        </div>
    </form>
</dialog>

<%@ include file="common/admin_footer.jsp" %>
