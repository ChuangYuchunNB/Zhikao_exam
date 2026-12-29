<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${fn:escapeXml(pageTitle)} - 智考在线考试系统</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body class="paper-body" data-ctx="${ctx}">
<header class="paper-top">
    <div class="paper-top-inner">
        <div class="paper-title">
            <span class="paper-subject">${exam.subjectIcon} ${fn:escapeXml(exam.subjectName)} · 满分 ${exam.totalScore} 分 · 及格线 ${exam.passScore} 分</span>
            <strong>${fn:escapeXml(exam.title)}</strong>
        </div>
        <div class="paper-timer" id="timerBox">
            <span class="timer-label">剩余时间</span>
            <span class="timer-value" id="timer">--:--</span>
        </div>
        <div class="paper-actions">
            <span class="save-status" id="saveStatus">已开启自动保存</span>
            <button type="button" class="btn btn-sm btn-outline-light" id="saveBtn">保存进度</button>
            <button type="button" class="btn btn-sm btn-accent" id="submitBtn">交 卷</button>
        </div>
    </div>
    <div class="paper-progress"><div class="progress-bar" id="progressBar"></div></div>
</header>

<div class="paper-wrap">
    <div class="paper-alert" id="riskAlert">
        <span class="pa-title">🛰️ 行为监测</span>
        <span id="riskText">页面行为监测中，请诚信作答</span>
        <span class="pa-num">切屏 <b id="switchCount">${record.switchCount}</b> / <span id="switchLimit">${exam.switchLimit}</span> 次</span>
        <span class="pa-num">离开页面 <b id="awayTime">${record.awaySeconds}</b> 秒</span>
    </div>

    <main class="paper-main">
        <div class="paper-tip">
            📌 答题须知：本卷共 ${fn:length(questions)} 题，满分 ${exam.totalScore} 分；系统每 30 秒自动保存一次作答进度；
            切屏次数超过 ${exam.switchLimit} 次系统将自动交卷，复制、粘贴、右键等操作会被记录为异常行为。
        </div>

        <c:forEach items="${questions}" var="q" varStatus="qs">
            <section class="q-card" id="q_${q.id}" data-qid="${q.id}" data-type="${q.type}">
                <div class="q-head">
                    <span class="q-no">${qs.index + 1}</span>
                    <span class="q-type">${q.typeName}</span>
                    <span class="q-score">${q.score} 分</span>
                    <span class="q-state" id="state_${q.id}"></span>
                </div>
                <div class="q-content">${fn:escapeXml(q.content)}</div>
                <c:choose>
                    <c:when test="${q.type == 1 || q.type == 2}">
                        <div class="opts ${q.type == 2 ? 'opts-multi' : ''}">
                            <c:forEach items="${q.optionList}" var="opt" varStatus="os">
                                <c:set var="letter" value="${fn:substring('ABCDEFGH', os.index, os.index + 1)}"/>
                                <label class="opt">
                                    <input type="${q.type == 1 ? 'radio' : 'checkbox'}" name="q_${q.id}" value="${letter}" ${fn:contains(q.studentAnswer, letter) ? 'checked' : ''}>
                                    <span class="opt-key">${letter}</span>
                                    <span class="opt-text">${fn:escapeXml(opt)}</span>
                                </label>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:when test="${q.type == 3}">
                        <div class="opts opts-judge">
                            <label class="opt">
                                <input type="radio" name="q_${q.id}" value="对" ${q.studentAnswer == '对' ? 'checked' : ''}>
                                <span class="opt-key">√</span><span class="opt-text">正确</span>
                            </label>
                            <label class="opt">
                                <input type="radio" name="q_${q.id}" value="错" ${q.studentAnswer == '错' ? 'checked' : ''}>
                                <span class="opt-key">×</span><span class="opt-text">错误</span>
                            </label>
                        </div>
                    </c:when>
                    <c:when test="${q.type == 4}">
                        <input class="q-input" type="text" name="q_${q.id}" maxlength="100" placeholder="请输入答案" value="${fn:escapeXml(q.studentAnswer)}">
                    </c:when>
                    <c:otherwise>
                        <textarea class="q-textarea" name="q_${q.id}" rows="5" maxlength="1000" placeholder="请在此作答，条理清晰地写出关键要点">${fn:escapeXml(q.studentAnswer)}</textarea>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:forEach>

        <div class="paper-footer">
            <button type="button" class="btn btn-lg btn-accent" id="submitBtn2">交卷并查看成绩</button>
            <span class="muted">交卷后不可修改答案，请确认所有题目均已作答</span>
        </div>
    </main>

    <aside class="paper-side">
        <div class="answer-card">
            <h4>答题卡 <span class="muted" style="font-size:12px;font-weight:500">点击题号快速定位</span></h4>
            <div class="legend">
                <span><i class="dot done"></i>已作答</span>
                <span><i class="dot"></i>未作答</span>
            </div>
            <div class="sheet">
                <c:forEach items="${questions}" var="q" varStatus="qs">
                    <a href="#q_${q.id}" class="sheet-no" data-qid="${q.id}">${qs.index + 1}</a>
                </c:forEach>
            </div>
            <div class="sheet-stat">已作答 <b id="doneCount">0</b> / ${fn:length(questions)} 题</div>
            <button type="button" class="btn btn-primary btn-block" id="submitBtn3">交 卷</button>
        </div>
        <div class="rule-card">
            <h5>考场纪律</h5>
            <ul>
                <li>独立作答，不得切换页面查阅资料</li>
                <li>切屏超过 ${exam.switchLimit} 次将自动交卷</li>
                <li>禁止复制、粘贴题目与答案内容</li>
                <li>倒计时结束后系统自动提交答卷</li>
            </ul>
        </div>
    </aside>
</div>

<form id="submitForm" action="${ctx}/exam/submit" method="post" class="hidden">
    <input type="hidden" name="id" value="${record.id}">
    <input type="hidden" name="answers" id="answersInput">
    <input type="hidden" name="auto" id="autoInput" value="0">
</form>

<script>
    window.ZK_EXAM = {
        recordId: ${record.id},
        remainSeconds: ${remainSeconds},
        switchLimit: ${exam.switchLimit},
        switchCount: ${record.switchCount},
        awaySeconds: ${record.awaySeconds},
        ctx: '${ctx}'
    };
</script>
<script src="${ctx}/static/js/exam.js"></script>
</body>
</html>
