<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>
<c:set var="examId" value="${exam.id}"/>

<div class="edit-layout">
    <!-- 基本信息 -->
    <div class="admin-card">
        <div class="card-head">
            <h3>📋 考试基本信息</h3>
            <span class="sub">保存后为草稿状态；在“考试管理”中点击发布后，学生才可在考试大厅看到并参加本场考试</span>
        </div>
        <div class="card-body">
            <c:if test="${not empty msg}">
                <div class="alert">${fn:escapeXml(msg)}</div>
            </c:if>
            <div class="form-group">
                <label>考试名称<span class="req">*</span></label>
                <input type="text" name="title" form="examForm" maxlength="100" value="${fn:escapeXml(exam.title)}" placeholder="如：Java程序设计期中测试" required>
            </div>
            <div class="form-row cols3">
                <div class="form-group">
                    <label>所属科目<span class="req">*</span></label>
                    <select name="subjectId" form="examForm" required>
                        <option value="">请选择科目</option>
                        <c:forEach items="${subjects}" var="s">
                            <option value="${s.id}" ${exam.subjectId == s.id ? 'selected' : ''}>${s.icon} ${fn:escapeXml(s.name)}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label>考试时长（分钟）<span class="req">*</span></label>
                    <input type="number" name="durationMin" form="examForm" min="5" max="300" value="${empty exam.durationMin ? 60 : exam.durationMin}" required>
                    <div class="hint">开考后按此时长倒计时，5~300 分钟</div>
                </div>
                <div class="form-group">
                    <label>允许切屏次数<span class="req">*</span></label>
                    <input type="number" name="switchLimit" form="examForm" min="0" max="20" value="${empty exam.switchLimit and empty examId ? 3 : exam.switchLimit}" required>
                    <div class="hint">切屏超过该次数由服务端强制交卷并标记为高风险</div>
                </div>
            </div>
            <div class="form-row cols3">
                <div class="form-group">
                    <label>开考时间<span class="req">*</span></label>
                    <input type="datetime-local" name="startTime" form="examForm" value="<fmt:formatDate value="${exam.startTime}" pattern="yyyy-MM-dd'T'HH:mm"/>" required>
                </div>
                <div class="form-group">
                    <label>结束时间<span class="req">*</span></label>
                    <input type="datetime-local" name="endTime" form="examForm" value="<fmt:formatDate value="${exam.endTime}" pattern="yyyy-MM-dd'T'HH:mm"/>" required>
                    <div class="hint">结束时间必须晚于开考时间</div>
                </div>
                <div class="form-group">
                    <label>及格分<span class="req">*</span></label>
                    <input type="number" name="passScore" form="examForm" min="1" step="0.5" value="${empty exam.passScore ? 60 : exam.passScore}" required>
                    <div class="hint">不能高于试卷总分（由所选题目分值累加）</div>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>答案公布方式</label>
                    <select name="showAnswer" form="examForm">
                        <option value="1" ${empty examId or exam.showAnswer != 0 ? 'selected' : ''}>交卷后公布标准答案与解析</option>
                        <option value="0" ${not empty examId and exam.showAnswer == 0 ? 'selected' : ''}>不公布答案（仅显示得分）</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>试卷状态</label>
                    <input type="text" value="${empty examId ? '新建考试 · 保存后为草稿' : '草稿 · 可编辑试卷与组卷'}" readonly>
                </div>
            </div>
            <div class="form-group">
                <label>考试说明</label>
                <textarea name="description" form="examForm" rows="3" maxlength="500" placeholder="填写考试范围、题型说明与注意事项（不超过 500 字），将展示在考试大厅与考试详情页">${fn:escapeXml(exam.description)}</textarea>
            </div>
        </div>
    </div>

    <!-- 组卷选题 -->
    <div class="admin-card">
        <div class="card-head">
            <h3>🧩 组卷选题</h3>
            <div class="selected-summary">已选 <b id="selectedCount">0</b> 题 · 试卷总分 <b id="totalScore">0</b> 分</div>
        </div>

        <!-- 候选题目筛选（独立 GET 表单，不嵌套在考试表单中） -->
        <form class="random-bar" method="get" action="${ctx}/admin/exam/edit" style="border-bottom:none">
            <span>🔍 筛选题库：</span>
            <input type="hidden" name="id" value="${examId}">
            <select name="qSubjectId">
                <option value="">全部科目</option>
                <c:forEach items="${subjects}" var="s">
                    <option value="${s.id}" ${qSubjectId == s.id ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
                </c:forEach>
            </select>
            <select name="qType">
                <option value="">全部题型</option>
                <option value="1" ${qType == 1 ? 'selected' : ''}>单选题</option>
                <option value="2" ${qType == 2 ? 'selected' : ''}>多选题</option>
                <option value="3" ${qType == 3 ? 'selected' : ''}>判断题</option>
                <option value="4" ${qType == 4 ? 'selected' : ''}>填空题</option>
                <option value="5" ${qType == 5 ? 'selected' : ''}>简答题</option>
            </select>
            <input type="text" name="qKeyword" placeholder="题干关键字" value="${fn:escapeXml(qKeyword)}" style="width:150px">
            <button type="submit" class="btn btn-outline btn-xs">筛选</button>
            <a class="btn btn-ghost btn-xs" href="${ctx}/admin/exam/edit?id=${examId}">重置筛选</a>
            <span class="muted" style="margin-left:auto;font-size:12.5px">当前候选题目 ${fn:length(questions)} 道（仅显示启用题目）</span>
        </form>
        <!-- 随机组卷 -->
        <div class="random-bar">
            <span>🎲 随机组卷：</span>
            <select id="randType">
                <option value="">全部题型</option>
                <option value="1">单选题</option>
                <option value="2">多选题</option>
                <option value="3">判断题</option>
                <option value="4">填空题</option>
                <option value="5">简答题</option>
            </select>
            <input type="number" id="randCount" min="1" max="50" value="5">
            <span>题</span>
            <button type="button" class="btn btn-accent btn-xs" id="randomBtn">随机抽题</button>
            <span class="muted" style="font-size:12.5px">在当前筛选结果中随机抽取并替换已选题目，分值使用题库建议分值，可再手动微调</span>
        </div>

        <div class="table-wrap">
            <table class="table candidate-table">
                <thead>
                <tr>
                    <th style="width:44px">选择</th>
                    <th>ID</th>
                    <th>题型</th>
                    <th>难度</th>
                    <th>题干</th>
                    <th>科目</th>
                    <th>本题分值</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${questions}" var="q">
                    <tr>
                        <td><input type="checkbox" name="questionId" form="examForm" value="${q.id}" data-type="${q.type}" data-score="${q.score}" ${q.selected == true ? 'checked' : ''} style="width:16px;height:16px;cursor:pointer"></td>
                        <td class="cell-sub">#${q.id}</td>
                        <td><span class="badge ${q.type == 5 ? 'badge-purple' : (q.type == 3 ? 'badge-orange' : 'badge-blue')}">${q.typeName}</span></td>
                        <td><span class="badge ${q.difficulty == 1 ? 'badge-green' : (q.difficulty == 2 ? 'badge-orange' : 'badge-red')}">${q.difficultyName}</span></td>
                        <td><div class="q-text">${fn:escapeXml(q.content)}</div></td>
                        <td class="cell-sub">${fn:escapeXml(q.subjectName)}</td>
                        <td><input type="number" class="score-input" name="score_${q.id}" form="examForm" min="0.5" max="100" step="0.5" value="${q.score}"> <span class="muted" style="font-size:12px">分</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty questions}">
                    <tr><td colspan="7"><div class="empty"><div class="emoji">🔍</div><p>当前筛选条件下没有可选题目，请调整筛选条件后重试。</p></div></td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<form id="examForm" method="post" action="${ctx}/admin/exam/edit">
    <input type="hidden" name="id" value="${examId}">
    <input type="hidden" name="qSubjectId" value="${fn:escapeXml(qSubjectId)}">
    <input type="hidden" name="qType" value="${fn:escapeXml(qType)}">
    <input type="hidden" name="qKeyword" value="${fn:escapeXml(qKeyword)}">
</form>

<div class="sticky-save">
    <button type="submit" form="examForm" class="btn btn-primary">💾 保存考试草稿</button>
    <a class="btn btn-ghost" href="${ctx}/admin/exams">取消返回</a>
    <span class="muted">保存成功后考试进入“草稿”状态；在考试管理中点击“发布”后学生即可在考试大厅看到本场考试</span>
</div>

<%@ include file="common/admin_footer.jsp" %>
