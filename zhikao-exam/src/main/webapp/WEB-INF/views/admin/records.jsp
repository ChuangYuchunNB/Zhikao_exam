<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/records">
        <select name="examId">
            <option value="">全部考试</option>
            <c:forEach items="${exams}" var="e">
                <option value="${e.id}" ${examId == e.id ? 'selected' : ''}>${fn:escapeXml(e.title)}</option>
            </c:forEach>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>进行中</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>待阅卷</option>
            <option value="2" ${status == 2 ? 'selected' : ''}>已完成</option>
        </select>
        <select name="riskLevel">
            <option value="">全部风险等级</option>
            <option value="NORMAL" ${riskLevel == 'NORMAL' ? 'selected' : ''}>正常</option>
            <option value="WARN" ${riskLevel == 'WARN' ? 'selected' : ''}>警告</option>
            <option value="HIGH" ${riskLevel == 'HIGH' ? 'selected' : ''}>高风险</option>
        </select>
        <input class="input" type="text" name="keyword" placeholder="考生姓名 / 学号 / 考试名称" value="${fn:escapeXml(keyword)}">
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/records">重置</a>
        <span class="spacer"></span>
        <span class="page-info">共 ${page.total} 份答卷</span>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>考生</th>
                <th>考试名称</th>
                <th>提交时间</th>
                <th>客观分</th>
                <th>主观分</th>
                <th>总分</th>
                <th>结果</th>
                <th>风险风控</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="r">
                <tr>
                    <td>
                        <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                        <div class="cell-sub">${r.studentNo}</div>
                    </td>
                    <td>
                        <div class="cell-strong">${fn:escapeXml(r.examTitle)}</div>
                        <div class="cell-sub">${r.subjectName}</div>
                    </td>
                    <td class="cell-sub">
                        <c:choose>
                            <c:when test="${empty r.submitTime}">—</c:when>
                            <c:otherwise><fmt:formatDate value="${r.submitTime}" pattern="MM-dd HH:mm"/></c:otherwise>
                        </c:choose>
                    </td>
                    <td>${r.objectiveScore}</td>
                    <td>${r.status == 1 ? '待阅卷' : r.subjectiveScore}</td>
                    <td class="cell-strong">${r.totalScore}</td>
                    <td>
                        <c:choose>
                            <c:when test="${r.status != 2}"><span class="badge badge-gray">未结算</span></c:when>
                            <c:when test="${r.passed == 1}"><span class="badge badge-green">已通过</span></c:when>
                            <c:otherwise><span class="badge badge-red">未通过</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <span class="badge ${r.riskLevel == 'HIGH' ? 'badge-red' : (r.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${r.riskLabel}</span>
                        <div class="cell-sub" style="margin-top:4px">切屏 ${r.switchCount} 次${r.autoSubmitted == 1 ? ' · 自动交卷' : ''}</div>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${r.status == 0}"><span class="badge badge-blue">进行中</span></c:when>
                            <c:when test="${r.status == 1}"><span class="badge badge-orange">待阅卷</span></c:when>
                            <c:otherwise><span class="badge badge-green">已完成</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <div class="actions">
                            <a class="btn btn-outline btn-xs" href="${ctx}/admin/record/detail?id=${r.id}">查看答卷</a>
                            <c:if test="${r.status == 1}">
                                <a class="btn btn-accent btn-xs" href="${ctx}/admin/grade/detail?id=${r.id}">去阅卷</a>
                            </c:if>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty page.list}">
                <tr><td colspan="10"><div class="empty"><div class="emoji">📭</div><p>没有找到符合条件的答卷。</p></div></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="common/admin_pager.jsp" %>
</div>

<%@ include file="common/admin_footer.jsp" %>
