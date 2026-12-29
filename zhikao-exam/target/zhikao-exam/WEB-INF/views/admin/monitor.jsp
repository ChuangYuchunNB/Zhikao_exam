<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<!-- 风险概览 -->
<div class="stat-grid">
    <div class="stat-card">
        <span class="ico">🧑‍💻</span>
        <div><div class="val">${fn:length(inProgress)}</div><div class="line">正在作答的考生</div></div>
    </div>
    <div class="stat-card">
        <span class="ico red">🚨</span>
        <div><div class="val">${overview.abnormalCount}</div><div class="line">高风险 / 异常答卷</div></div>
    </div>
    <div class="stat-card">
        <span class="ico orange">🛰️</span>
        <div><div class="val">${overview.behaviorCount}</div><div class="line">累计异常行为日志</div></div>
    </div>
    <div class="stat-card">
        <span class="ico purple">✍️</span>
        <div><div class="val">${overview.pendingCount}</div><div class="line">待阅卷答卷</div></div>
    </div>
</div>

<!-- 风险等级分布条 -->
<div class="admin-card">
    <div class="card-head">
        <h3>📊 答卷风险等级分布</h3>
        <span class="sub">依据切屏次数上限与异常行为数量综合判定：切屏超过上限为高风险，切屏 ≥ 1 次或异常行为 ≥ 2 次为警告</span>
    </div>
    <div class="card-body">
        <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:14px">
            <c:forEach items="${riskStats}" var="rs" varStatus="st">
                <div class="meta-box" style="display:flex;align-items:center;justify-content:space-between;padding:16px 18px">
                    <div>
                        <div class="m-label">${rs.name}答卷</div>
                        <div class="m-val" style="font-size:26px;color:${st.index == 0 ? 'var(--success)' : (st.index == 1 ? 'var(--warn)' : 'var(--danger)')}">${rs.value} <span style="font-size:13px;font-weight:500;color:var(--muted)">份</span></div>
                    </div>
                    <span class="badge ${st.index == 0 ? 'badge-green' : (st.index == 1 ? 'badge-warn' : 'badge-red')}" style="font-size:13px;padding:4px 12px">${rs.name}</span>
                </div>
            </c:forEach>
        </div>
    </div>
</div>

<!-- 正在作答 + 异常答卷 -->
<div class="dash-cols">
    <div class="admin-card">
        <div class="card-head">
            <h3>🧑‍💻 正在作答的考生</h3>
            <span class="sub">进入本页时已自动将超时答卷收卷</span>
        </div>
        <c:choose>
            <c:when test="${empty inProgress}">
                <div class="empty" style="padding:30px 16px">
                    <div class="emoji">☕</div>
                    <p>当前没有正在作答的考生。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>考生</th><th>考试</th><th>开始时间</th><th>切屏</th><th>风险</th><th>操作</th></tr></thead>
                        <tbody>
                        <c:forEach items="${inProgress}" var="r">
                            <tr>
                                <td>
                                    <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                                    <div class="cell-sub">${r.studentNo}</div>
                                </td>
                                <td>${fn:escapeXml(r.examTitle)}</td>
                                <td class="cell-sub"><fmt:formatDate value="${r.startTime}" pattern="MM-dd HH:mm:ss"/></td>
                                <td>${r.switchCount} / ${r.switchLimit}</td>
                                <td><span class="badge ${r.riskLevel == 'HIGH' ? 'badge-red' : (r.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${r.riskLabel}</span></td>
                                <td><a class="btn btn-outline btn-xs" href="${ctx}/admin/record/detail?id=${r.id}">查看</a></td>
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
            <h3>⚠️ 高风险与警告答卷</h3>
            <a class="link-more" href="${ctx}/admin/records?riskLevel=HIGH">全部成绩 ›</a>
        </div>
        <c:choose>
            <c:when test="${empty highRecords and empty warnRecords}">
                <div class="empty" style="padding:30px 16px">
                    <div class="emoji">✅</div>
                    <p>暂无高风险或警告答卷，考风考纪良好。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>考生</th><th>考试</th><th>切屏</th><th>风险</th><th>总分</th><th>操作</th></tr></thead>
                        <tbody>
                        <c:forEach items="${highRecords}" var="r">
                            <tr>
                                <td>
                                    <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                                    <div class="cell-sub">${r.studentNo}</div>
                                </td>
                                <td>
                                    ${fn:escapeXml(r.examTitle)}
                                    <c:if test="${r.autoSubmitted == 1}"><div class="cell-sub">自动交卷</div></c:if>
                                </td>
                                <td class="cell-strong text-danger">${r.switchCount} / ${r.switchLimit}</td>
                                <td><span class="badge badge-red">高风险</span></td>
                                <td>${r.status == 1 ? '待阅卷' : r.totalScore}</td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-outline btn-xs" href="${ctx}/admin/record/detail?id=${r.id}">查看答卷</a>
                                        <c:if test="${r.status == 1}"><a class="btn btn-accent btn-xs" href="${ctx}/admin/grade/detail?id=${r.id}">去阅卷</a></c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:forEach items="${warnRecords}" var="r">
                            <tr>
                                <td>
                                    <div class="cell-strong">${fn:escapeXml(r.realName)}</div>
                                    <div class="cell-sub">${r.studentNo}</div>
                                </td>
                                <td>${fn:escapeXml(r.examTitle)}</td>
                                <td>${r.switchCount} / ${r.switchLimit}</td>
                                <td><span class="badge badge-warn">警告</span></td>
                                <td>${r.status == 1 ? '待阅卷' : r.totalScore}</td>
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

<!-- 异常行为日志流水 -->
<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/monitor">
        <select name="risk">
            <option value="">全部风险等级</option>
            <option value="NORMAL" ${risk == 'NORMAL' ? 'selected' : ''}>正常</option>
            <option value="WARN" ${risk == 'WARN' ? 'selected' : ''}>警告</option>
            <option value="HIGH" ${risk == 'HIGH' ? 'selected' : ''}>高风险</option>
        </select>
        <input class="input" type="text" name="keyword" placeholder="考生姓名 / 账号 / 考试名称" value="${fn:escapeXml(keyword)}">
        <button type="submit" class="btn btn-primary btn-sm">筛选日志</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/monitor">重置</a>
        <span class="spacer"></span>
        <span class="page-info">最近 ${fn:length(behaviors)} 条行为日志</span>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>发生时间</th>
                <th>考生</th>
                <th>考试</th>
                <th>行为类型</th>
                <th>行为详情</th>
                <th>答卷风险</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${behaviors}" var="b">
                <tr>
                    <td class="cell-sub"><fmt:formatDate value="${b.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                    <td>
                        <div class="cell-strong">${fn:escapeXml(b.realName)}</div>
                        <div class="cell-sub">@${b.userName}</div>
                    </td>
                    <td>${fn:escapeXml(b.examTitle)}</td>
                    <td>
                        <span class="badge ${b.behaviorType == 'SWITCH' ? 'badge-red' : (b.behaviorType == 'BLUR' ? 'badge-warn' : 'badge-orange')}">${b.typeName}</span>
                    </td>
                    <td class="cell-sub">${fn:escapeXml(b.detail)}</td>
                    <td>
                        <span class="badge ${b.riskLevel == 'HIGH' ? 'badge-red' : (b.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${b.riskLevel == 'HIGH' ? '高风险' : (b.riskLevel == 'WARN' ? '警告' : '正常')}</span>
                    </td>
                    <td><a class="btn btn-outline btn-xs" href="${ctx}/admin/record/detail?id=${b.recordId}">查看答卷</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty behaviors}">
                <tr><td colspan="7"><div class="empty"><div class="emoji">✅</div><p>没有符合条件的异常行为日志。</p></div></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="common/admin_footer.jsp" %>
