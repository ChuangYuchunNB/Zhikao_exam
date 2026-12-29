<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/taglib.jsp" %>
<%@ include file="common/header.jsp" %>
<main class="container">
    <!-- 首屏横幅 -->
    <section class="hero">
        <div class="hero-content">
            <span class="hero-tag">✦ 2026-2027 学年 · 期末在线考试进行中</span>
            <h1>以考促学，<em>智考</em>护航<br>每一场在线考试</h1>
            <p class="lead">从在线组卷、限时答题到自动判分、主观题阅卷与异常行为监测，智考为课程考核提供一站式在线考试体验。</p>
            <div class="hero-btns">
                <a class="btn btn-white btn-lg" href="${ctx}/exam/hall">进入考试大厅 →</a>
                <a class="btn btn-outline-light btn-lg" href="${ctx}/notice/list">查看考试公告</a>
            </div>
            <div class="hero-stats">
                <div>
                    <div class="num">${overview.examCount}<small>场</small></div>
                    <div class="label">已开展在线考试</div>
                </div>
                <div>
                    <div class="num">${overview.questionCount}<small>道</small></div>
                    <div class="label">题库精选题目</div>
                </div>
                <div>
                    <div class="num">${overview.studentCount}<small>人</small></div>
                    <div class="label">注册学生人数</div>
                </div>
                <div>
                    <div class="num">${overview.recordCount}<small>份</small></div>
                    <div class="label">累计提交答卷</div>
                </div>
            </div>
        </div>
        <div class="hero-visual">
            <div class="paper-mock">
                <div class="pm-head"><b>Java程序设计期中测试</b><span class="pm-timer">09:42</span></div>
                <div class="pm-line w84"></div>
                <div class="pm-line w52"></div>
                <div class="pm-opt on"><i></i><span class="pm-line w70" style="margin:0;flex:1"></span></div>
                <div class="pm-opt"><i></i><span class="pm-line w52" style="margin:0;flex:1"></span></div>
                <div class="pm-opt"><i></i><span class="pm-line w70" style="margin:0;flex:1"></span></div>
                <div class="pm-bar"><span></span></div>
            </div>
            <div class="hero-badge"><b>答题进度已自动保存</b>每 30 秒自动保存一次</div>
        </div>
    </section>

    <!-- 最新公告 -->
    <c:if test="${not empty notices}">
        <div class="notice-board">
            <div class="tag">📢 考试公告</div>
            <div class="list">
                <c:forEach items="${notices}" var="n" varStatus="st">
                    <c:if test="${st.index < 3}">
                        <a href="${ctx}/notice/detail?id=${n.id}">
                            <span class="dot"></span>
                            <span class="txt"><c:if test="${n.top == 1}"><span class="badge badge-orange">置顶</span> </c:if>${fn:escapeXml(n.title)}</span>
                            <time><fmt:formatDate value="${n.createTime}" pattern="MM-dd"/></time>
                        </a>
                    </c:if>
                </c:forEach>
            </div>
            <a class="link-more" href="${ctx}/notice/list">全部公告 ›</a>
        </div>
    </c:if>

    <!-- 科目导航 -->
    <section class="section">
        <div class="section-head">
            <div>
                <div class="section-title">考试科目</div>
                <div class="section-sub">覆盖计算机核心课程，按科目筛选对应考试与题库</div>
            </div>
            <a class="link-more" href="${ctx}/exam/hall">查看全部考试 ›</a>
        </div>
        <div class="subject-grid">
            <c:forEach items="${subjects}" var="s">
                <a class="subject-item" href="${ctx}/exam/hall?subjectId=${s.id}">
                    <span class="ico">${s.icon}</span>
                    <span>
                        <strong>${fn:escapeXml(s.name)}</strong>
                        <small>${s.questionCount} 道题目</small>
                    </span>
                </a>
            </c:forEach>
        </div>
    </section>

    <!-- 正在进行中的考试 -->
    <section class="section">
        <div class="section-head">
            <div>
                <div class="section-title">正在进行中的考试</div>
                <div class="section-sub">在规定时间窗口内开考，开考后按考试时长倒计时，超时将自动交卷</div>
            </div>
            <a class="link-more" href="${ctx}/exam/hall?state=ongoing">更多考试 ›</a>
        </div>
        <c:choose>
            <c:when test="${empty ongoingExams}">
                <div class="card empty">
                    <div class="emoji">🗓️</div>
                    <p>当前没有正在进行中的考试，敬请关注后续考试安排。</p>
                    <a class="btn btn-outline" href="${ctx}/exam/hall">浏览考试大厅</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="exam-grid cols3">
                    <c:forEach items="${ongoingExams}" var="e">
                        <article class="exam-card state-ongoing">
                            <div class="ec-top">
                                <span class="ec-subject">${e.subjectIcon} ${fn:escapeXml(e.subjectName)}</span>
                                <span class="badge badge-green">● 进行中</span>
                            </div>
                            <h3><a href="${ctx}/exam/detail?id=${e.id}">${fn:escapeXml(e.title)}</a></h3>
                            <p class="ec-desc">${fn:escapeXml(e.description)}</p>
                            <div class="ec-meta">
                                <div><div class="m-label">考试时长</div><div class="m-val">${e.durationMin} 分钟</div></div>
                                <div><div class="m-label">试卷总分</div><div class="m-val">${e.totalScore} 分</div></div>
                                <div><div class="m-label">题目数量</div><div class="m-val">${e.questionCount} 题</div></div>
                                <div><div class="m-label">截止时间</div><div class="m-val"><fmt:formatDate value="${e.endTime}" pattern="MM-dd HH:mm"/></div></div>
                            </div>
                            <div class="ec-foot">
                                <span class="my-state">
                                    <c:choose>
                                        <c:when test="${empty sessionScope.loginUser}">登录后可参加考试</c:when>
                                        <c:when test="${e.myRecordId != null and e.myRecordStatus == 0}"><span class="badge badge-blue">答题中</span></c:when>
                                        <c:when test="${e.myRecordId != null and e.myRecordStatus == 1}"><span class="badge badge-orange">待阅卷</span></c:when>
                                        <c:when test="${e.myRecordId != null and e.myRecordStatus == 2}"><span class="badge ${e.myTotalScore >= 60 ? 'badge-green' : 'badge-red'}">已完成 ${e.myTotalScore} 分</span></c:when>
                                        <c:otherwise><span class="muted">${e.recordCount} 人已参考</span></c:otherwise>
                                    </c:choose>
                                </span>
                                <c:choose>
                                    <c:when test="${empty sessionScope.loginUser}">
                                        <a class="btn btn-primary btn-sm" href="${ctx}/login">登录参加</a>
                                    </c:when>
                                    <c:when test="${e.myRecordId != null and e.myRecordStatus == 0}">
                                        <a class="btn btn-accent btn-sm" href="${ctx}/exam/paper?id=${e.myRecordId}">继续作答</a>
                                    </c:when>
                                    <c:when test="${e.myRecordId != null}">
                                        <a class="btn btn-outline btn-sm" href="${ctx}/exam/result?id=${e.myRecordId}">查看成绩</a>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="btn btn-primary btn-sm" href="${ctx}/exam/detail?id=${e.id}">查看详情</a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- 最近考试记录 -->
    <c:if test="${not empty sessionScope.loginUser and not empty myRecords}">
        <section class="section">
            <div class="section-head">
                <div>
                    <div class="section-title">我的最近考试</div>
                    <div class="section-sub">答卷提交后客观题即时判分，含简答题的试卷由教师阅卷后公布总分</div>
                </div>
                <a class="link-more" href="${ctx}/my/records">全部记录 ›</a>
            </div>
            <div class="card table-wrap">
                <table class="table">
                    <thead>
                    <tr><th>考试名称</th><th>提交时间</th><th>客观题</th><th>主观题</th><th>总分</th><th>状态</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${myRecords}" var="r" varStatus="st">
                        <c:if test="${st.index < 3}">
                            <tr>
                                <td class="cell-strong">${fn:escapeXml(r.examTitle)}</td>
                                <td class="cell-sub"><fmt:formatDate value="${r.submitTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                                <td>${r.objectiveScore}</td>
                                <td>${r.status == 1 ? '待阅卷' : r.subjectiveScore}</td>
                                <td class="cell-strong">${r.totalScore}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.status == 0}"><span class="badge badge-blue">进行中</span></c:when>
                                        <c:when test="${r.status == 1}"><span class="badge badge-orange">待阅卷</span></c:when>
                                        <c:when test="${r.passed == 1}"><span class="badge badge-green">已通过</span></c:when>
                                        <c:otherwise><span class="badge badge-red">未通过</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.status == 0}"><a class="btn btn-accent btn-xs" href="${ctx}/exam/paper?id=${r.id}">继续作答</a></c:when>
                                        <c:otherwise><a class="btn btn-outline btn-xs" href="${ctx}/exam/result?id=${r.id}">查看解析</a></c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:if>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    </c:if>

    <!-- 平台特色 -->
    <section class="section">
        <div class="section-head">
            <div>
                <div class="section-title">平台特色</div>
                <div class="section-sub">借鉴“校园考试异常行为识别系统”的风控思路，在 JavaWeb 课程设计中完整落地在线考试闭环</div>
            </div>
        </div>
        <div class="exam-grid cols3">
            <div class="card card-pad">
                <div class="stat-mini" style="box-shadow:none;border:none;padding:0">
                    <span class="ico">⏱️</span>
                    <div><b>限时答题</b><span>服务端校验时间窗口与剩余时长</span></div>
                </div>
                <p class="muted mt-8">开考后按试卷时长倒计时，剩余时间以服务端为准，倒计时结束或超出考试结束时间将自动交卷。</p>
            </div>
            <div class="card card-pad">
                <div class="stat-mini" style="box-shadow:none;border:none;padding:0">
                    <span class="ico">🛰️</span>
                    <div><b>行为风控</b><span>切屏、失焦、复制、粘贴实时记录</span></div>
                </div>
                <p class="muted mt-8">每次异常操作实时上报服务端，按切屏次数划分正常 / 警告 / 高风险三级，切屏超限由服务端强制交卷。</p>
            </div>
            <div class="card card-pad">
                <div class="stat-mini" style="box-shadow:none;border:none;padding:0">
                    <span class="ico">🎯</span>
                    <div><b>自动判分</b><span>客观题秒级出分，主观题在线阅卷</span></div>
                </div>
                <p class="muted mt-8">单选、多选、判断、填空交卷即自动判分并收录错题；简答题进入阅卷中心由教师打分后结算总分。</p>
            </div>
        </div>
    </section>
</main>
<%@ include file="common/footer.jsp" %>
