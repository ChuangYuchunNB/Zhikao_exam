<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="alert alert-info" style="margin:0">
    ✍️ <b>阅卷说明：</b>含简答题的试卷交卷后客观题已自动判分，答卷进入“待阅卷”状态；请对照参考答案为每道简答题打分，提交后系统自动结算总分、判定是否及格并向考生推送成绩通知。
</div>

<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/grades">
        <input class="input" type="text" name="keyword" placeholder="考生姓名 / 学号 / 考试名称" value="${fn:escapeXml(keyword)}">
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/grades">重置</a>
        <span class="spacer"></span>
        <span class="page-info">待阅卷 ${page.total} 份</span>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>考生</th>
                <th>考试名称</th>
                <th>提交时间</th>
                <th>客观题得分</th>
                <th>主观题</th>
                <th>切屏 / 风险等级</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="r">
                <tr>
                    <td>
                        <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                        <div class="cell-sub">${r.studentNo} · @${r.userName}</div>
                    </td>
                    <td>
                        <div class="cell-strong">${fn:escapeXml(r.examTitle)}</div>
                        <div class="cell-sub">${r.subjectName}</div>
                    </td>
                    <td class="cell-sub"><fmt:formatDate value="${r.submitTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                    <td class="cell-strong">${r.objectiveScore} 分</td>
                    <td><span class="badge badge-orange">含简答题 · 待评分</span></td>
                    <td>
                        <span class="badge ${r.riskLevel == 'HIGH' ? 'badge-red' : (r.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${r.riskLabel}</span>
                        <div class="cell-sub" style="margin-top:4px">切屏 ${r.switchCount} 次${r.autoSubmitted == 1 ? ' · 自动交卷' : ''}</div>
                    </td>
                    <td>
                        <a class="btn btn-accent btn-sm" href="${ctx}/admin/grade/detail?id=${r.id}">去阅卷 →</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty page.list}">
                <tr>
                    <td colspan="7">
                        <div class="empty">
                            <div class="emoji">🎉</div>
                            <p>太棒了，当前没有待阅卷的答卷。</p>
                            <a class="btn btn-outline btn-sm" href="${ctx}/admin/records">查看全部成绩</a>
                        </div>
                    </td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="common/admin_pager.jsp" %>
</div>

<%@ include file="common/admin_footer.jsp" %>
