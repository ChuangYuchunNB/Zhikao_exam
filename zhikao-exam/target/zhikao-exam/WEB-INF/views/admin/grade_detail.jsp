<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>
<c:set var="backUrl" value="${ctx}/admin/grades"/>
<c:if test="${adminActive == 'records'}"><c:set var="backUrl" value="${ctx}/admin/records"/></c:if>

<!-- 答卷概览 -->
<div class="admin-card">
    <div class="card-head" style="flex-wrap:wrap">
        <h3>📄 ${fn:escapeXml(record.examTitle)}</h3>
        <a class="link-more" href="${backUrl}">← 返回列表</a>
    </div>
    <div class="card-body">
        <div class="flex-between" style="flex-wrap:wrap;align-items:flex-start">
            <div style="display:flex;flex-direction:column;gap:6px;font-size:13.5px;color:var(--ink-2)">
                <div>
                    <span class="muted">考生：</span><b style="color:var(--ink)">${fn:escapeXml(record.realName)}</b>
                    <span class="muted">（${record.studentNo} · @${record.userName}）</span>
                </div>
                <div>
                    <span class="muted">作答时间：</span><fmt:formatDate value="${record.startTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    <span class="muted"> · 交卷时间：</span>
                    <c:choose>
                        <c:when test="${empty record.submitTime}">尚未交卷</c:when>
                        <c:otherwise><fmt:formatDate value="${record.submitTime}" pattern="yyyy-MM-dd HH:mm:ss"/></c:otherwise>
                    </c:choose>
                </div>
                <div>
                    <span class="muted">风险等级：</span>
                    <span class="badge ${record.riskLevel == 'HIGH' ? 'badge-red' : (record.riskLevel == 'WARN' ? 'badge-warn' : 'badge-green')}">${record.riskLabel}</span>
                    <span class="muted"> · 切屏 ${record.switchCount} / ${record.switchLimit} 次 · 离开页面 ${record.awaySeconds} 秒</span>
                    <c:if test="${record.autoSubmitted == 1}"><span class="badge badge-red" style="margin-left:6px">自动交卷</span></c:if>
                    <c:if test="${record.abnormal == 1}"><span class="badge badge-red" style="margin-left:6px">异常答卷</span></c:if>
                </div>
            </div>
            <div>
                <c:choose>
                    <c:when test="${record.status == 0}"><span class="badge badge-blue" style="font-size:14px">进行中</span></c:when>
                    <c:when test="${record.status == 1}"><span class="badge badge-orange" style="font-size:14px">待阅卷</span></c:when>
                    <c:when test="${record.passed == 1}"><span class="badge badge-green" style="font-size:14px">✓ 已完成 · 已通过</span></c:when>
                    <c:otherwise><span class="badge badge-red" style="font-size:14px">✗ 已完成 · 未通过</span></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    <div class="grade-summary" style="border-top:1px solid var(--line);background:#fcfcff">
        <div class="gs-item">
            <div class="l">客观题得分（自动判分）</div>
            <div class="v text-primary">${record.objectiveScore}</div>
        </div>
        <div class="gs-divider"></div>
        <div class="gs-item">
            <div class="l">主观题得分（教师阅卷）</div>
            <div class="v">
                <c:choose>
                    <c:when test="${record.status == 1}"><span class="text-accent" style="font-size:16px">待阅卷</span></c:when>
                    <c:otherwise>${record.subjectiveScore}</c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="gs-divider"></div>
        <div class="gs-item">
            <div class="l">总分</div>
            <div class="v">${record.status == 1 ? record.objectiveScore : record.totalScore}<span class="muted" style="font-size:13px;font-weight:500"> / ${exam.totalScore}</span></div>
        </div>
        <div class="gs-divider"></div>
        <div class="gs-item">
            <div class="l">及格线</div>
            <div class="v">${record.passScore}</div>
        </div>
        <div class="gs-divider"></div>
        <div class="gs-item">
            <div class="l">作答题目 / 异常行为</div>
            <div class="v">${fn:length(questions)} 题 / ${fn:length(behaviors)} 条</div>
        </div>
    </div>
</div>

<c:if test="${record.status == 0}">
    <div class="alert alert-warn" style="margin:0">该答卷仍在作答中（尚未交卷），当前仅可查看考生实时保存的作答内容，暂不能阅卷评分。</div>
</c:if>

<!-- 逐题作答 -->
<c:if test="${not readonly}">
<form id="gradeForm" method="post" action="${ctx}/admin/grade/submit">
    <input type="hidden" name="id" value="${record.id}">
</c:if>
<c:forEach items="${questions}" var="q" varStatus="qs">
    <div class="grade-question">
        <div class="q-head">
            <span class="q-no">${qs.index + 1}</span>
            <span class="q-type">${q.typeName}</span>
            <span class="q-score">满分 ${q.score} 分</span>
            <c:choose>
                <c:when test="${q.type == 5}">
                    <span class="badge badge-purple" style="margin-left:auto">
                        <c:choose>
                            <c:when test="${record.status == 1}">主观题 · 待阅卷评分</c:when>
                            <c:otherwise>主观题 · 已阅卷</c:otherwise>
                        </c:choose>
                    </span>
                </c:when>
                <c:when test="${q.correct == true}">
                    <span class="badge badge-green" style="margin-left:auto">✓ 回答正确 +${q.score} 分</span>
                </c:when>
                <c:when test="${empty q.studentAnswer}">
                    <span class="badge badge-gray" style="margin-left:auto">未作答 +0 分</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-red" style="margin-left:auto">✗ 回答错误 +0 分</span>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="q-content" style="font-size:15px;margin-bottom:14px">${fn:escapeXml(q.content)}</div>

        <c:choose>
            <c:when test="${q.type == 1 || q.type == 2}">
                <div class="opts ro">
                    <c:forEach items="${q.optionList}" var="opt" varStatus="os">
                        <c:set var="letter" value="${fn:substring('ABCDEFGH', os.index, os.index + 1)}"/>
                        <div class="opt ${fn:contains(q.answer, letter) ? 'opt-correct' : ''} ${fn:contains(q.studentAnswer, letter) ? 'opt-picked' : ''}">
                            <span class="opt-key">${letter}</span>
                            <span class="opt-text">${fn:escapeXml(opt)}</span>
                            <c:if test="${fn:contains(q.studentAnswer, letter)}"><span class="opt-tag">考生选择</span></c:if>
                            <c:if test="${fn:contains(q.answer, letter)}"><span class="opt-tag" style="color:var(--success)">标准答案</span></c:if>
                        </div>
                    </c:forEach>
                </div>
                <div class="ans-grid mt-16">
                    <div class="ans-box ${q.correct == true ? 'ok' : 'bad'}">
                        <span class="ans-label">考生答案</span>
                        <span class="ans-val">${empty q.studentAnswer ? '未作答' : fn:escapeXml(q.studentAnswer)}</span>
                    </div>
                    <div class="ans-box ok">
                        <span class="ans-label">标准答案</span>
                        <span class="ans-val">${q.answer}</span>
                    </div>
                </div>
            </c:when>
            <c:when test="${q.type == 3 || q.type == 4}">
                <div class="ans-grid">
                    <div class="ans-box ${q.correct == true ? 'ok' : 'bad'}">
                        <span class="ans-label">考生答案</span>
                        <span class="ans-val">${empty q.studentAnswer ? '未作答' : fn:escapeXml(q.studentAnswer)}</span>
                    </div>
                    <div class="ans-box ok">
                        <span class="ans-label">标准答案</span>
                        <span class="ans-val">${fn:escapeXml(q.answer)}</span>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ans-box plain">
                    <span class="ans-label">考生作答</span>
                    <span class="ans-val">${empty q.studentAnswer ? '未作答' : fn:escapeXml(q.studentAnswer)}</span>
                </div>
                <div class="ans-box plain ok mt-16">
                    <span class="ans-label">参考答案与评分要点</span>
                    <span class="ans-val">${fn:escapeXml(q.answer)}</span>
                </div>
                <c:choose>
                    <c:when test="${not readonly}">
                        <div class="score-entry">
                            <span>✍️ 本题得分：</span>
                            <input type="number" name="score_${q.id}" min="0" max="${q.score}" step="0.5" value="0" required>
                            <span>/ ${q.score} 分</span>
                            <span class="muted" style="margin-left:auto;font-size:12.5px">请对照参考答案合理给分，支持 0.5 分档</span>
                        </div>
                    </c:when>
                    <c:when test="${record.status == 2}">
                        <div class="score-entry" style="background:var(--success-soft);border-color:#bfe8cf">
                            <span>✅ 本题已由阅卷教师评分，得分已计入主观题总分（主观题合计 ${record.subjectiveScore} 分）</span>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="score-entry" style="background:#f4f6fb;border-color:var(--line)">
                            <span>⏳ 该答卷尚未进入待阅卷状态，暂不能评分</span>
                        </div>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty q.analysis}">
            <div class="solution">
                <b>💡 答案解析：</b>${fn:escapeXml(q.analysis)}
            </div>
        </c:if>
    </div>
</c:forEach>
<c:if test="${not readonly}">
    <div class="grade-submit">
        <button type="submit" class="btn btn-primary btn-lg">✓ 提交阅卷结果</button>
        <span class="muted">提交后将结算总分（客观分 + 主观分）、判定是否及格，并向考生推送成绩通知</span>
    </div>
</form>
</c:if>

<!-- 异常行为日志 -->
<div class="admin-card">
    <div class="card-head">
        <h3>🛰️ 异常行为日志</h3>
        <span class="sub">共 ${fn:length(behaviors)} 条记录</span>
    </div>
    <c:choose>
        <c:when test="${empty behaviors}">
            <div class="empty" style="padding:26px 16px"><div class="emoji">✅</div><p>该考生在作答过程中未触发任何异常行为记录。</p></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead><tr><th>发生时间</th><th>行为类型</th><th>行为详情</th></tr></thead>
                    <tbody>
                    <c:forEach items="${behaviors}" var="b">
                        <tr>
                            <td class="cell-sub"><fmt:formatDate value="${b.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                            <td><span class="badge ${b.behaviorType == 'SWITCH' ? 'badge-red' : (b.behaviorType == 'BLUR' ? 'badge-warn' : 'badge-orange')}">${b.typeName}</span></td>
                            <td>${fn:escapeXml(b.detail)}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="common/admin_footer.jsp" %>
