<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/questions">
        <select name="subjectId">
            <option value="">全部科目</option>
            <c:forEach items="${subjects}" var="s">
                <option value="${s.id}" ${subjectId == s.id ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
            </c:forEach>
        </select>
        <select name="type">
            <option value="">全部题型</option>
            <option value="1" ${type == 1 ? 'selected' : ''}>单选题</option>
            <option value="2" ${type == 2 ? 'selected' : ''}>多选题</option>
            <option value="3" ${type == 3 ? 'selected' : ''}>判断题</option>
            <option value="4" ${type == 4 ? 'selected' : ''}>填空题</option>
            <option value="5" ${type == 5 ? 'selected' : ''}>简答题</option>
        </select>
        <select name="difficulty">
            <option value="">全部难度</option>
            <option value="1" ${difficulty == 1 ? 'selected' : ''}>简单</option>
            <option value="2" ${difficulty == 2 ? 'selected' : ''}>中等</option>
            <option value="3" ${difficulty == 3 ? 'selected' : ''}>困难</option>
        </select>
        <input class="input" type="text" name="keyword" placeholder="搜索题干关键字" value="${fn:escapeXml(keyword)}">
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/questions">重置</a>
        <span class="spacer"></span>
        <span class="page-info">共 ${page.total} 道题目</span>
        <button type="button" class="btn btn-accent btn-sm" data-modal="question">＋ 新增题目</button>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>题型</th>
                <th>题干</th>
                <th>科目</th>
                <th>难度</th>
                <th>建议分值</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="q">
                <tr>
                    <td class="cell-sub">#${q.id}</td>
                    <td><span class="badge ${q.type == 5 ? 'badge-purple' : (q.type == 3 ? 'badge-orange' : 'badge-blue')}">${q.typeName}</span></td>
                    <td>
                        <div style="max-width:400px;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden" title="${fn:escapeXml(q.content)}">${fn:escapeXml(q.content)}</div>
                    </td>
                    <td class="cell-sub">${q.subjectIcon} ${fn:escapeXml(q.subjectName)}</td>
                    <td><span class="badge ${q.difficulty == 1 ? 'badge-green' : (q.difficulty == 2 ? 'badge-orange' : 'badge-red')}">${q.difficultyName}</span></td>
                    <td class="cell-strong">${q.score} 分</td>
                    <td>
                        <c:choose>
                            <c:when test="${q.status == 1}"><span class="badge badge-green">启用</span></c:when>
                            <c:otherwise><span class="badge badge-gray">停用</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <div class="actions">
                            <button type="button" class="btn btn-outline btn-xs" data-modal="question" data-id="${q.id}"
                                    data-subjectid="${q.subjectId}" data-type="${q.type}" data-difficulty="${q.difficulty}"
                                    data-score="${q.score}" data-status="${q.status}" data-content="${fn:escapeXml(q.content)}"
                                    data-answer="${fn:escapeXml(q.answer)}" data-analysis="${fn:escapeXml(q.analysis)}"
                                    data-options="${fn:escapeXml(q.options)}">编辑</button>
                            <form method="post" action="${ctx}/admin/questions" data-confirm="确定删除该题目吗？被试卷引用的题目无法删除。">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${q.id}">
                                <input type="hidden" name="page" value="${page.pageNum}">
                                <button type="submit" class="btn btn-danger-ghost btn-xs">删除</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty page.list}">
                <tr><td colspan="8"><div class="empty"><div class="emoji">📭</div><p>没有找到符合条件的题目。</p></div></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="common/admin_pager.jsp" %>
</div>

<!-- 新增 / 编辑题目弹窗 -->
<dialog class="modal wide" id="questionDialog">
    <form method="post" action="${ctx}/admin/questions">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="">
        <input type="hidden" name="page" value="${page.pageNum}">
        <div class="modal-head">
            <h3 class="modal-title">新增题目</h3>
            <button type="button" class="modal-x" data-close>×</button>
        </div>
        <div class="modal-body">
            <div class="form-row cols3">
                <div class="form-group">
                    <label>所属科目<span class="req">*</span></label>
                    <select name="subjectId" required>
                        <option value="">请选择科目</option>
                        <c:forEach items="${subjects}" var="s">
                            <option value="${s.id}">${s.icon} ${fn:escapeXml(s.name)}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label>题型<span class="req">*</span></label>
                    <select name="type" id="qType" required>
                        <option value="1">单选题</option>
                        <option value="2">多选题</option>
                        <option value="3">判断题</option>
                        <option value="4">填空题</option>
                        <option value="5">简答题</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>难度<span class="req">*</span></label>
                    <select name="difficulty" required>
                        <option value="1">简单</option>
                        <option value="2" selected>中等</option>
                        <option value="3">困难</option>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>建议分值<span class="req">*</span></label>
                    <input type="number" name="score" min="0.5" max="100" step="0.5" value="5" required>
                    <div class="hint">组卷时默认使用该分值，可在组卷页逐题调整</div>
                </div>
                <div class="form-group">
                    <label>状态</label>
                    <select name="status">
                        <option value="1">启用（可被组卷）</option>
                        <option value="0">停用</option>
                    </select>
                </div>
            </div>
            <div class="form-group">
                <label>题干<span class="req">*</span></label>
                <textarea name="content" rows="3" maxlength="1000" placeholder="请输入题目内容，填空题可用 ____ 表示空格" required></textarea>
            </div>
            <div class="form-group" id="optionBlock">
                <label>选项（2~8 个，字母由系统自动编号）</label>
                <div class="opt-rows" id="optionRows"></div>
                <button type="button" class="link-btn mt-8" id="addOptionBtn">＋ 添加选项</button>
            </div>
            <div class="form-group">
                <label>正确答案<span class="req">*</span></label>
                <input type="text" id="qAnswer" name="answer" maxlength="500" required>
                <div class="hint" id="answerHint">填写正确选项字母，如 B；选项列表中的字母由系统自动编号。</div>
            </div>
            <div class="form-group">
                <label>答案解析</label>
                <textarea name="analysis" rows="2" maxlength="1000" placeholder="用于成绩解析页与错题本展示，可填写解题思路或评分要点"></textarea>
            </div>
        </div>
        <div class="modal-foot">
            <button type="button" class="btn btn-ghost" data-close>取消</button>
            <button type="submit" class="btn btn-primary">保存题目</button>
        </div>
    </form>
</dialog>

<%@ include file="common/admin_footer.jsp" %>
