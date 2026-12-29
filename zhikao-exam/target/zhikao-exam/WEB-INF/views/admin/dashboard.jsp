<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<!-- 总览指标 -->
<div class="stat-grid">
    <div class="stat-card">
        <span class="ico">👥</span>
        <div><div class="val">${overview.studentCount}</div><div class="line">注册学生人数</div></div>
    </div>
    <div class="stat-card">
        <span class="ico green">📝</span>
        <div><div class="val">${overview.questionCount}</div><div class="line">启用题库题目</div></div>
    </div>
    <div class="stat-card">
        <span class="ico purple">🗂️</span>
        <div><div class="val">${overview.examCount}</div><div class="line">已发布 / 已结束考试</div></div>
    </div>
    <div class="stat-card">
        <span class="ico cyan">🏆</span>
        <div><div class="val">${overview.recordCount}</div><div class="line">累计提交答卷</div></div>
    </div>
    <div class="stat-card">
        <span class="ico orange">✍️</span>
        <div><div class="val">${overview.pendingCount}</div><div class="line">待阅卷答卷（含简答题）</div></div>
    </div>
    <div class="stat-card">
        <span class="ico red">🚨</span>
        <div><div class="val">${overview.abnormalCount}</div><div class="line">异常答卷（高风险）</div></div>
    </div>
    <div class="stat-card">
        <span class="ico purple">📈</span>
        <div><div class="val">${overview.avgScore}</div><div class="line">已完成答卷平均分</div></div>
    </div>
    <div class="stat-card">
        <span class="ico green">🎯</span>
        <div><div class="val">${overview.passRate}%</div><div class="line">已完成答卷及格率</div></div>
    </div>
</div>

<!-- 图表 -->
<div class="chart-grid">
    <div class="chart-card">
        <div class="ch-head"><h3>各科目题量分布</h3><span>启用题目数量 · 环形图</span></div>
        <div class="chart-box"><canvas id="chartSubject"></canvas></div>
    </div>
    <div class="chart-card">
        <div class="ch-head"><h3>近 7 天考试人次与平均分</h3><span>柱：交卷人次 · 折线：平均分（右轴 0~100）</span></div>
        <div class="chart-box"><canvas id="chartTrend"></canvas></div>
    </div>
    <div class="chart-card">
        <div class="ch-head"><h3>答卷风险等级分布</h3><span>切屏 / 异常行为综合判定 · 环形图</span></div>
        <div class="chart-box"><canvas id="chartRisk"></canvas></div>
    </div>
    <div class="chart-card">
        <div class="ch-head"><h3>已完成答卷成绩分布</h3><span>按分数段统计人数 · 柱状图</span></div>
        <div class="chart-box"><canvas id="chartScore"></canvas></div>
    </div>
</div>

<!-- 待办与最近动态 -->
<div class="dash-cols">
    <div class="admin-card">
        <div class="card-head">
            <h3>✍️ 待阅卷答卷</h3>
            <a class="link-more" href="${ctx}/admin/grades">进入阅卷中心 ›</a>
        </div>
        <c:choose>
            <c:when test="${empty pendingRecords}">
                <div class="empty" style="padding:30px 16px">
                    <div class="emoji">🎉</div>
                    <p>太棒了，当前没有待阅卷的答卷。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>考生</th><th>考试</th><th>提交时间</th><th>客观分</th><th>操作</th></tr></thead>
                        <tbody>
                        <c:forEach items="${pendingRecords}" var="r">
                            <tr>
                                <td>
                                    <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                                    <div class="cell-sub">${r.studentNo}</div>
                                </td>
                                <td>${fn:escapeXml(r.examTitle)}</td>
                                <td class="cell-sub"><fmt:formatDate value="${r.submitTime}" pattern="MM-dd HH:mm"/></td>
                                <td class="cell-strong">${r.objectiveScore}</td>
                                <td><a class="btn btn-accent btn-xs" href="${ctx}/admin/grade/detail?id=${r.id}">去阅卷</a></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="admin-card">
        <div class="card-head">
            <h3>🕒 最近考试记录</h3>
            <a class="link-more" href="${ctx}/admin/records">成绩管理 ›</a>
        </div>
        <c:choose>
            <c:when test="${empty recentRecords}">
                <div class="empty" style="padding:30px 16px"><div class="emoji">📭</div><p>暂无考试记录。</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>考生</th><th>考试</th><th>总分</th><th>状态</th><th>风控</th><th>操作</th></tr></thead>
                        <tbody>
                        <c:forEach items="${recentRecords}" var="r">
                            <tr>
                                <td>
                                    <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                                    <div class="cell-sub">${r.studentNo}</div>
                                </td>
                                <td>${fn:escapeXml(r.examTitle)}</td>
                                <td class="cell-strong">${r.totalScore}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.status == 0}"><span class="badge badge-blue">进行中</span></c:when>
                                        <c:when test="${r.status == 1}"><span class="badge badge-orange">待阅卷</span></c:when>
                                        <c:when test="${r.passed == 1}"><span class="badge badge-green">已完成</span></c:when>
                                        <c:otherwise><span class="badge badge-red">未及格</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><span class="badge ${r.riskLevel == 'HIGH' ? 'badge-red' : (r.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${r.riskLabel}</span></td>
                                <td><a class="btn btn-outline btn-xs" href="${ctx}/admin/record/detail?id=${r.id}">查看答卷</a></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="common/admin_footer.jsp" %>
