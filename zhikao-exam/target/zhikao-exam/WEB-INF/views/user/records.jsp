<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <div class="uc-layout">
        <%@ include file="../common/user_sidebar.jsp" %>
        <div class="uc-main">
            <div class="uc-head">
                <h2>我的考试</h2>
                <p>查看每场考试的作答状态、成绩与逐题解析；含简答题的试卷需教师阅卷后公布总分</p>
            </div>

            <c:choose>
                <c:when test="${empty page.list}">
                    <div class="card empty">
                        <div class="emoji">📝</div>
                        <p>你还没有参加任何考试，快去考试大厅看看吧。</p>
                        <a class="btn btn-primary" href="${ctx}/exam/hall">前往考试大厅</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card table-wrap">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>考试名称</th>
                                <th>作答时间</th>
                                <th>状态</th>
                                <th>成绩</th>
                                <th>行为风控</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${page.list}" var="r">
                                <tr>
                                    <td>
                                        <div class="cell-strong"><a href="${ctx}/exam/detail?id=${r.examId}">${fn:escapeXml(r.examTitle)}</a></div>
                                        <div class="cell-sub">${r.subjectName}</div>
                                    </td>
                                    <td class="cell-sub">
                                        开始 <fmt:formatDate value="${r.startTime}" pattern="MM-dd HH:mm"/><br>
                                        提交
                                        <c:choose>
                                            <c:when test="${empty r.submitTime}">—</c:when>
                                            <c:otherwise><fmt:formatDate value="${r.submitTime}" pattern="MM-dd HH:mm"/></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${r.status == 0}"><span class="badge badge-blue">进行中</span></c:when>
                                            <c:when test="${r.status == 1}"><span class="badge badge-orange">待阅卷</span></c:when>
                                            <c:when test="${r.passed == 1}"><span class="badge badge-green">✓ 已通过</span></c:when>
                                            <c:otherwise><span class="badge badge-red">✗ 未通过</span></c:otherwise>
                                        </c:choose>
                                        <c:if test="${r.autoSubmitted == 1}"><div style="margin-top:4px"><span class="badge badge-red">自动交卷</span></div></c:if>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${r.status == 0}"><span class="muted">答题中…</span></c:when>
                                            <c:otherwise>
                                                <div class="cell-strong">${r.status == 1 ? r.objectiveScore : r.totalScore} 分</div>
                                                <div class="cell-sub">
                                                    <c:choose>
                                                        <c:when test="${r.status == 1}">客观题得分 · 主观题待阅卷</c:when>
                                                        <c:otherwise>总分 / 及格线 ${r.passScore} 分</c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <span class="badge ${r.riskLevel == 'HIGH' ? 'badge-red' : (r.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${r.riskLabel}</span>
                                        <div class="cell-sub" style="margin-top:4px">切屏 ${r.switchCount} 次<c:if test="${r.awaySeconds > 0}"> · 离开 ${r.awaySeconds} 秒</c:if></div>
                                    </td>
                                    <td>
                                        <div class="actions">
                                            <c:choose>
                                                <c:when test="${r.status == 0}">
                                                    <a class="btn btn-accent btn-xs" href="${ctx}/exam/paper?id=${r.id}">继续作答</a>
                                                </c:when>
                                                <c:otherwise>
                                                    <a class="btn btn-primary btn-xs" href="${ctx}/exam/result?id=${r.id}">查看解析</a>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                        <%@ include file="../common/pager.jsp" %>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>
<%@ include file="../common/footer.jsp" %>
