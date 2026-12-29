<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <div class="breadcrumb">
        <a href="${ctx}/home">首页</a><span>/</span>
        <a href="${ctx}/exam/hall">考试大厅</a><span>/</span>
        <span>${fn:escapeXml(exam.title)}</span>
    </div>

    <div class="detail-layout">
        <div class="detail-main">
            <section class="card detail-head">
                <div class="flex-center" style="flex-wrap:wrap;gap:8px">
                    <span class="ec-subject">${exam.subjectIcon} ${fn:escapeXml(exam.subjectName)}</span>
                    <c:choose>
                        <c:when test="${exam.state == 'ongoing'}"><span class="badge badge-green">● 进行中</span></c:when>
                        <c:when test="${exam.state == 'upcoming'}"><span class="badge badge-orange">◷ 即将开始</span></c:when>
                        <c:otherwise><span class="badge badge-gray">✓ 已结束</span></c:otherwise>
                    </c:choose>
                    <c:if test="${not empty record and record.autoSubmitted == 1}"><span class="badge badge-red">自动交卷</span></c:if>
                </div>
                <h1>${fn:escapeXml(exam.title)}</h1>
                <p class="desc">${fn:escapeXml(exam.description)}</p>
                <div class="meta-grid">
                    <div class="meta-box">
                        <div class="m-label">开考时间</div>
                        <div class="m-val" style="font-size:14px"><fmt:formatDate value="${exam.startTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">结束时间</div>
                        <div class="m-val" style="font-size:14px"><fmt:formatDate value="${exam.endTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">考试时长</div>
                        <div class="m-val">${exam.durationMin} 分钟</div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">试卷总分 / 及格分</div>
                        <div class="m-val">${exam.totalScore} 分 / ${exam.passScore} 分</div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">题目数量</div>
                        <div class="m-val">${exam.questionCount} 题</div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">允许切屏次数</div>
                        <div class="m-val">${exam.switchLimit} 次</div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">已参考人数</div>
                        <div class="m-val">${exam.recordCount} 人</div>
                    </div>
                    <div class="meta-box">
                        <div class="m-label">答案公布</div>
                        <div class="m-val">${exam.showAnswer == 1 ? '交卷后可查看解析' : '不公布答案'}</div>
                    </div>
                </div>
            </section>

            <section class="card">
                <div class="card-head">
                    <h3>📋 考场规则与答题须知</h3>
                    <span class="sub">请务必在开考前仔细阅读</span>
                </div>
                <div class="card-body">
                    <ul class="rule-list">
                        <li><b>01</b><span>请使用本人账号登录并独立完成作答，不得替考、抄袭或与他人交流传递答案。</span></li>
                        <li><b>02</b><span>点击“开始考试”后系统立即开始计时，倒计时结束时无论是否作答完毕都将由系统自动交卷。</span></li>
                        <li><b>03</b><span>答题过程中页面每 30 秒自动保存一次作答进度，也可手动点击“保存进度”，刷新页面不会丢失已作答内容。</span></li>
                        <li><b>04</b><span>考试期间切换标签页或最小化窗口将被记录为一次切屏，切屏次数超过 ${exam.switchLimit} 次时系统将强制交卷并标记为异常答卷。</span></li>
                        <li><b>05</b><span>窗口失焦、复制题目、粘贴外部文本、使用右键菜单等操作均会被记录到异常行为日志，作为成绩认定的参考依据。</span></li>
                        <li><b>06</b><span>交卷后客观题（单选、多选、判断、填空）即时判分并展示逐题解析；含简答题的试卷需等待教师阅卷后公布总分。</span></li>
                    </ul>
                </div>
            </section>
        </div>

        <aside class="detail-side">
            <div class="card side-card">
                <c:choose>
                    <c:when test="${empty sessionScope.loginUser}">
                        <div class="status-line">🔐 请先登录后参加考试</div>
                        <a class="btn btn-primary btn-lg btn-block" href="${ctx}/login">立即登录</a>
                        <a class="btn btn-ghost btn-block mt-8" href="${ctx}/register">注册学生账号</a>
                        <ul class="side-tips">
                            <li>登录后可查看个人考试记录与错题本</li>
                            <li>系统中未登录状态无法提交答卷</li>
                        </ul>
                    </c:when>
                    <c:when test="${exam.state == 'upcoming'}">
                        <div class="status-line" style="background:var(--accent-soft);color:var(--accent-dark)">◷ 考试尚未开始</div>
                        <div class="side-score">
                            <div class="big" style="font-size:24px"><fmt:formatDate value="${exam.startTime}" pattern="MM-dd HH:mm"/></div>
                            <div class="muted" style="font-size:12.5px">准时开考</div>
                        </div>
                        <button class="btn btn-primary btn-lg btn-block" disabled>尚未到开考时间</button>
                        <ul class="side-tips">
                            <li>开考时间前无法进入答题页面</li>
                            <li>建议提前 5 分钟登录系统做好准备</li>
                        </ul>
                    </c:when>
                    <c:when test="${exam.state == 'ended' or exam.state == 'draft'}">
                        <div class="status-line" style="background:#eef1f7;color:#5b6985">✓ 考试已结束</div>
                        <c:choose>
                            <c:when test="${not empty record}">
                                <div class="side-score">
                                    <div class="big">${record.totalScore}<small> / ${exam.totalScore} 分</small></div>
                                    <div class="muted" style="font-size:12.5px">
                                        <c:choose>
                                            <c:when test="${record.status == 0}">答卷尚未提交</c:when>
                                            <c:when test="${record.status == 1}">客观题得分 · 主观题待阅卷</c:when>
                                            <c:when test="${record.passed == 1}">已通过 · 及格线 ${exam.passScore} 分</c:when>
                                            <c:otherwise>未通过 · 及格线 ${exam.passScore} 分</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                <c:choose>
                                    <c:when test="${record.status == 0}"><a class="btn btn-outline btn-lg btn-block" href="${ctx}/exam/result?id=${record.id}">查看答卷</a></c:when>
                                    <c:otherwise><a class="btn btn-primary btn-lg btn-block" href="${ctx}/exam/result?id=${record.id}">查看成绩与解析</a></c:otherwise>
                                </c:choose>
                            </c:when>
                            <c:otherwise>
                                <button class="btn btn-ghost btn-lg btn-block" disabled>本场考试已结束</button>
                                <ul class="side-tips">
                                    <li>你未参加本场考试，可关注考试大厅其他进行中的考试</li>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:when test="${not empty record and record.status == 0}">
                        <div class="status-line">📝 你有一场考试正在进行中</div>
                        <div class="side-score">
                            <div class="big"><fmt:formatDate value="${record.startTime}" pattern="HH:mm"/></div>
                            <div class="muted" style="font-size:12.5px">开始作答时间 · 倒计时持续进行中</div>
                        </div>
                        <a class="btn btn-accent btn-lg btn-block" href="${ctx}/exam/paper?id=${record.id}">继续作答 →</a>
                        <ul class="side-tips">
                            <li>重新进入后已作答内容自动恢复</li>
                            <li>作答时间不会因离开页面而暂停</li>
                        </ul>
                    </c:when>
                    <c:when test="${not empty record}">
                        <div class="status-line" style="background:var(--success-soft);color:#116b34">✓ 你已完成本场考试</div>
                        <div class="side-score">
                            <div class="big">${record.totalScore}<small> / ${exam.totalScore} 分</small></div>
                            <div class="muted" style="font-size:12.5px">
                                <c:choose>
                                    <c:when test="${record.status == 1}">客观题 ${record.objectiveScore} 分 · 主观题待阅卷</c:when>
                                    <c:when test="${record.passed == 1}">已通过 · 及格线 ${exam.passScore} 分</c:when>
                                    <c:otherwise>未通过 · 及格线 ${exam.passScore} 分</c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <a class="btn btn-primary btn-lg btn-block" href="${ctx}/exam/result?id=${record.id}">查看成绩与解析</a>
                        <ul class="side-tips">
                            <li>同一场考试每人仅有一次作答机会</li>
                            <li>答错的客观题已自动收录到错题本</li>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <div class="status-line">⏱️ 考试进行中，可立即开考</div>
                        <div class="side-score">
                            <div class="big">${exam.durationMin}<small> 分钟</small></div>
                            <div class="muted" style="font-size:12.5px">开考后连续计时 · 共 ${exam.questionCount} 题</div>
                        </div>
                        <form method="post" action="${ctx}/exam/start" data-confirm="开始考试后系统将立即开始计时，倒计时结束会自动交卷。确定现在开始考试吗？">
                            <input type="hidden" name="examId" value="${exam.id}">
                            <button type="submit" class="btn btn-accent btn-lg btn-block">开始考试 →</button>
                        </form>
                        <ul class="side-tips">
                            <li>请确保网络稳定，尽量使用电脑端浏览器作答</li>
                            <li>切屏超过 ${exam.switchLimit} 次系统将自动交卷</li>
                            <li>交卷后不可修改答案，请合理安排时间</li>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>
        </aside>
    </div>
</main>
<%@ include file="../common/footer.jsp" %>
