<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <section class="page-banner">
        <h1>考试大厅</h1>
        <p>查看已发布的考试安排，在规定时间窗口内进入考试；开考后请独立作答，系统将实时记录异常行为。</p>
    </section>

    <form class="filter-bar" method="get" action="${ctx}/exam/hall">
        <div class="state-tabs">
            <a class="${empty state ? 'active' : ''}" href="${ctx}/exam/hall?keyword=${fn:escapeXml(fn:replace(keyword, ' ', '+'))}">全部</a>
            <a class="${state == 'ongoing' ? 'active' : ''}" href="${ctx}/exam/hall?state=ongoing">进行中</a>
            <a class="${state == 'upcoming' ? 'active' : ''}" href="${ctx}/exam/hall?state=upcoming">即将开始</a>
            <a class="${state == 'ended' ? 'active' : ''}" href="${ctx}/exam/hall?state=ended">已结束</a>
        </div>
        <select class="input" name="subjectId" style="width:170px">
            <option value="">全部科目</option>
            <c:forEach items="${subjects}" var="s">
                <option value="${s.id}" ${subjectId == s.id ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
            </c:forEach>
        </select>
        <input class="input" type="text" name="keyword" placeholder="搜索考试名称" value="${fn:escapeXml(keyword)}" style="width:220px">
        <c:if test="${not empty state}"><input type="hidden" name="state" value="${fn:escapeXml(state)}"></c:if>
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/exam/hall">重置</a>
        <span class="spacer"></span>
        <span class="muted">共找到 ${page.total} 场考试</span>
    </form>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="card empty">
                <div class="emoji">🔍</div>
                <p>没有找到符合条件的考试，换个筛选条件试试吧。</p>
                <a class="btn btn-outline" href="${ctx}/exam/hall">查看全部考试</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="exam-grid">
                <c:forEach items="${page.list}" var="e">
                    <article class="exam-card state-${e.state}">
                        <div class="ec-top">
                            <span class="ec-subject">${e.subjectIcon} ${fn:escapeXml(e.subjectName)}</span>
                            <c:choose>
                                <c:when test="${e.state == 'ongoing'}"><span class="badge badge-green">● 进行中</span></c:when>
                                <c:when test="${e.state == 'upcoming'}"><span class="badge badge-orange">◷ 即将开始</span></c:when>
                                <c:otherwise><span class="badge badge-gray">✓ 已结束</span></c:otherwise>
                            </c:choose>
                        </div>
                        <h3><a href="${ctx}/exam/detail?id=${e.id}">${fn:escapeXml(e.title)}</a></h3>
                        <p class="ec-desc">${fn:escapeXml(e.description)}</p>
                        <div class="ec-meta">
                            <div>
                                <div class="m-label">开考时间</div>
                                <div class="m-val"><fmt:formatDate value="${e.startTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                            </div>
                            <div>
                                <div class="m-label">结束时间</div>
                                <div class="m-val"><fmt:formatDate value="${e.endTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                            </div>
                            <div>
                                <div class="m-label">时长 / 满分</div>
                                <div class="m-val">${e.durationMin} 分钟 / ${e.totalScore} 分</div>
                            </div>
                            <div>
                                <div class="m-label">题目 / 参考</div>
                                <div class="m-val">${e.questionCount} 题 / ${e.recordCount} 人</div>
                            </div>
                        </div>
                        <div class="ec-foot">
                            <span class="my-state">
                                <c:choose>
                                    <c:when test="${empty sessionScope.loginUser}">
                                        <span class="muted">及格线 ${e.passScore} 分 · 登录后可参加考试</span>
                                    </c:when>
                                    <c:when test="${e.myRecordId != null and e.myRecordStatus == 0}">
                                        <span class="badge badge-blue">答题进行中</span><span class="muted">点击继续作答，倒计时不会暂停</span>
                                    </c:when>
                                    <c:when test="${e.myRecordId != null and e.myRecordStatus == 1}">
                                        <span class="badge badge-orange">待阅卷</span><span class="muted">客观题 ${e.myTotalScore} 分</span>
                                    </c:when>
                                    <c:when test="${e.myRecordId != null and e.myRecordStatus == 2}">
                                        <span class="badge ${e.myTotalScore >= e.passScore ? 'badge-green' : 'badge-red'}">已完成 · ${e.myTotalScore} 分</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="muted">及格线 ${e.passScore} 分 · 允许切屏 ${e.switchLimit} 次</span>
                                    </c:otherwise>
                                </c:choose>
                            </span>
                            <c:choose>
                                <c:when test="${empty sessionScope.loginUser}">
                                    <c:choose>
                                        <c:when test="${e.state == 'ongoing'}"><a class="btn btn-primary btn-sm" href="${ctx}/login">登录参加</a></c:when>
                                        <c:otherwise><a class="btn btn-outline btn-sm" href="${ctx}/exam/detail?id=${e.id}">查看详情</a></c:otherwise>
                                    </c:choose>
                                </c:when>
                                <c:when test="${e.myRecordId != null and e.myRecordStatus == 0}">
                                    <a class="btn btn-accent btn-sm" href="${ctx}/exam/paper?id=${e.myRecordId}">继续作答</a>
                                </c:when>
                                <c:when test="${e.myRecordId != null}">
                                    <a class="btn btn-outline btn-sm" href="${ctx}/exam/result?id=${e.myRecordId}">查看成绩与解析</a>
                                </c:when>
                                <c:when test="${e.state == 'ongoing'}">
                                    <a class="btn btn-primary btn-sm" href="${ctx}/exam/detail?id=${e.id}">立即考试</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-outline btn-sm" href="${ctx}/exam/detail?id=${e.id}">查看详情</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </article>
                </c:forEach>
            </div>
            <div class="card mt-24">
                <%@ include file="../common/pager.jsp" %>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="../common/footer.jsp" %>
