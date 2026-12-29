<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <div class="breadcrumb">
        <a href="${ctx}/home">首页</a><span>/</span>
        <a href="${ctx}/my/records">我的考试</a><span>/</span>
        <span>成绩与解析</span>
    </div>

    <!-- 成绩总览 -->
    <section class="card result-banner">
        <div class="rb-info">
            <div class="rb-top">
                <span class="ec-subject">${exam.subjectIcon} ${fn:escapeXml(exam.subjectName)}</span>
                <c:choose>
                    <c:when test="${record.status == 1}"><span class="badge badge-orange">待阅卷</span></c:when>
                    <c:when test="${record.passed == 1}"><span class="badge badge-green">✓ 已通过</span></c:when>
                    <c:otherwise><span class="badge badge-red">✗ 未通过</span></c:otherwise>
                </c:choose>
                <c:choose>
                    <c:when test="${record.riskLevel == 'HIGH'}"><span class="badge badge-red">⚠ 高风险答卷</span></c:when>
                    <c:when test="${record.riskLevel == 'WARN'}"><span class="badge badge-warn">⚠ 警告</span></c:when>
                    <c:otherwise><span class="badge badge-green">行为正常</span></c:otherwise>
                </c:choose>
                <c:if test="${record.autoSubmitted == 1}"><span class="badge badge-red">自动交卷</span></c:if>
            </div>
            <h1>${fn:escapeXml(record.examTitle)}</h1>
            <div class="rb-meta">
                <span>开始作答：<fmt:formatDate value="${record.startTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                <span>交卷时间：<fmt:formatDate value="${record.submitTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                <span>及格线：${record.passScore} 分</span>
                <span>考试时长：${record.durationMin} 分钟</span>
            </div>
            <div class="rb-tags">
                <c:if test="${record.status == 1}">
                    <span class="badge badge-orange">客观题 ${record.objectiveScore} 分</span>
                    <span class="badge badge-blue">主观题待教师阅卷</span>
                </c:if>
                <c:if test="${record.switchCount > 0}"><span class="badge badge-warn">切屏 ${record.switchCount} 次（上限 ${record.switchLimit} 次）</span></c:if>
                <c:if test="${record.awaySeconds > 0}"><span class="badge badge-gray">离开页面 ${record.awaySeconds} 秒</span></c:if>
            </div>
        </div>
        <div class="score-ring ${record.status == 2 and record.passed != 1 ? 'fail' : ''}" style="--pct: ${record.status == 2 ? record.totalScore / exam.totalScore * 100 : record.objectiveScore / exam.totalScore * 100}%">
            <span class="sr-num">${record.status == 1 ? record.objectiveScore : record.totalScore}</span>
            <span class="sr-label">${record.status == 1 ? '客观题得分 / ' : '总分 / '}${exam.totalScore}</span>
        </div>
    </section>

    <c:if test="${record.status == 1}">
        <div class="alert alert-warn mt-16">
            📝 本卷包含简答题，你的答卷已提交并进入待阅卷状态，客观题得分 <b>${record.objectiveScore}</b> 分。
            教师完成主观题阅卷后，总分将自动更新并通过站内消息通知你。
        </div>
    </c:if>

    <!-- 分数构成 -->
    <div class="score-cards">
        <div class="score-card">
            <div class="sc-label">客观题得分（自动判分）</div>
            <div class="sc-val text-primary">${record.objectiveScore}<span class="muted" style="font-size:13px;font-weight:500"> 分</span></div>
        </div>
        <div class="score-card">
            <div class="sc-label">主观题得分（教师阅卷）</div>
            <div class="sc-val">${record.status == 1 ? '待阅卷' : record.subjectiveScore}<c:if test="${record.status == 2}"><span class="muted" style="font-size:13px;font-weight:500"> 分</span></c:if></div>
        </div>
        <div class="score-card">
            <div class="sc-label">切屏次数 / 上限</div>
            <div class="sc-val ${record.abnormal == 1 ? 'text-danger' : ''}">${record.switchCount}<span class="muted" style="font-size:13px;font-weight:500"> / ${record.switchLimit} 次</span></div>
        </div>
        <div class="score-card">
            <div class="sc-label">异常行为记录</div>
            <div class="sc-val">${fn:length(behaviors)}<span class="muted" style="font-size:13px;font-weight:500"> 条</span></div>
        </div>
    </div>

    <!-- 行为记录 -->
    <c:if test="${not empty behaviors}">
        <section class="card mt-24">
            <div class="card-head">
                <h3>🛰️ 考试期间行为记录</h3>
                <span class="sub">共记录 ${fn:length(behaviors)} 条异常行为，供阅卷与成绩认定参考</span>
            </div>
            <div class="card-body behavior-list">
                <c:forEach items="${behaviors}" var="b">
                    <div class="behavior-item">
                        <time><fmt:formatDate value="${b.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></time>
                        <span class="badge ${b.behaviorType == 'SWITCH' ? 'badge-red' : (b.behaviorType == 'BLUR' ? 'badge-warn' : 'badge-orange')}">${b.typeName}</span>
                        <span>${fn:escapeXml(b.detail)}</span>
                    </div>
                </c:forEach>
            </div>
        </section>
    </c:if>

    <!-- 逐题解析 -->
    <section class="section" style="padding-bottom:0">
        <div class="section-head">
            <div>
                <div class="section-title">逐题作答与解析</div>
                <div class="section-sub">共 ${fn:length(questions)} 题 · 客观题即时判分，答错的客观题已自动加入错题本</div>
            </div>
            <c:if test="${not canViewAnswer}">
                <span class="badge badge-gray">本场考试未开放答案公布</span>
            </c:if>
        </div>
        <div class="analysis-list">
            <c:forEach items="${questions}" var="q" varStatus="qs">
                <article class="q-card">
                    <div class="q-head">
                        <span class="q-no">${qs.index + 1}</span>
                        <span class="q-type">${q.typeName}</span>
                        <span class="q-score">${q.score} 分</span>
                        <c:choose>
                            <c:when test="${q.type == 5}">
                                <span class="badge badge-blue" style="margin-left:auto">主观题</span>
                            </c:when>
                            <c:when test="${q.correct == true}">
                                <span class="badge badge-green" style="margin-left:auto">✓ 回答正确 +${q.score} 分</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-red" style="margin-left:auto">✗ 回答错误 +0 分</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="q-content">${fn:escapeXml(q.content)}</div>

                    <c:choose>
                        <c:when test="${q.type == 1 || q.type == 2}">
                            <div class="opts ro">
                                <c:forEach items="${q.optionList}" var="opt" varStatus="os">
                                    <c:set var="letter" value="${fn:substring('ABCDEFGH', os.index, os.index + 1)}"/>
                                    <div class="opt ${canViewAnswer && fn:contains(q.answer, letter) ? 'opt-correct' : ''} ${fn:contains(q.studentAnswer, letter) ? 'opt-picked' : ''}">
                                        <span class="opt-key">${letter}</span>
                                        <span class="opt-text">${fn:escapeXml(opt)}</span>
                                        <c:if test="${fn:contains(q.studentAnswer, letter)}"><span class="opt-tag">你的选择</span></c:if>
                                    </div>
                                </c:forEach>
                            </div>
                            <div class="ans-grid mt-16">
                                <div class="ans-box ${q.correct == true ? 'ok' : 'bad'}">
                                    <span class="ans-label">你的答案</span>
                                    <span class="ans-val">${empty q.studentAnswer ? '未作答' : fn:escapeXml(q.studentAnswer)}</span>
                                </div>
                                <c:if test="${canViewAnswer}">
                                    <div class="ans-box ok">
                                        <span class="ans-label">标准答案</span>
                                        <span class="ans-val">${q.answer}</span>
                                    </div>
                                </c:if>
                            </div>
                        </c:when>
                        <c:when test="${q.type == 3 || q.type == 4}">
                            <div class="ans-grid">
                                <div class="ans-box ${q.correct == true ? 'ok' : 'bad'}">
                                    <span class="ans-label">你的答案</span>
                                    <span class="ans-val">${empty q.studentAnswer ? '未作答' : fn:escapeXml(q.studentAnswer)}</span>
                                </div>
                                <c:if test="${canViewAnswer}">
                                    <div class="ans-box ok">
                                        <span class="ans-label">标准答案</span>
                                        <span class="ans-val">${fn:escapeXml(q.answer)}</span>
                                    </div>
                                </c:if>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="ans-box plain">
                                <span class="ans-label">你的作答</span>
                                <span class="ans-val">${empty q.studentAnswer ? '未作答' : fn:escapeXml(q.studentAnswer)}</span>
                            </div>
                            <c:if test="${canViewAnswer and record.status == 2}">
                                <div class="ans-box plain ok mt-16">
                                    <span class="ans-label">参考答案</span>
                                    <span class="ans-val">${fn:escapeXml(q.answer)}</span>
                                </div>
                            </c:if>
                        </c:otherwise>
                    </c:choose>

                    <c:if test="${canViewAnswer and not empty q.analysis}">
                        <div class="solution">
                            <b>💡 答案解析：</b>${fn:escapeXml(q.analysis)}
                        </div>
                    </c:if>
                </article>
            </c:forEach>
        </div>
    </section>

    <div class="mt-24" style="display:flex;gap:12px;flex-wrap:wrap">
        <a class="btn btn-primary" href="${ctx}/my/records">← 返回我的考试</a>
        <a class="btn btn-outline" href="${ctx}/my/wrong">查看错题本</a>
        <a class="btn btn-outline" href="${ctx}/exam/hall">继续参加其他考试</a>
    </div>
</main>
<%@ include file="../common/footer.jsp" %>
