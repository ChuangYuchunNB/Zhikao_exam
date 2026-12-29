<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <div class="uc-layout">
        <%@ include file="../common/user_sidebar.jsp" %>
        <div class="uc-main">
            <div class="uc-head flex-between" style="align-items:flex-start">
                <div>
                    <h2>错题本 <span class="badge badge-red">${wrongCount} 道错题</span></h2>
                    <p>交卷时答错的客观题会自动收录到这里，并附带标准答案与解析，复习掌握后可移出错题本</p>
                </div>
            </div>

            <form class="filter-bar" method="get" action="${ctx}/my/wrong" style="margin:0">
                <label class="muted">按科目筛选：</label>
                <select class="input" name="subjectId" style="width:180px">
                    <option value="">全部科目</option>
                    <c:forEach items="${subjects}" var="s">
                        <option value="${s.id}" ${subjectId == s.id ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
                    </c:forEach>
                </select>
                <button type="submit" class="btn btn-primary btn-sm">筛选</button>
                <a class="btn btn-ghost btn-sm" href="${ctx}/my/wrong">重置</a>
                <span class="spacer"></span>
                <span class="muted">错题本支持按科目复习，答错次数会累计显示</span>
            </form>

            <c:choose>
                <c:when test="${empty page.list}">
                    <div class="card empty">
                        <div class="emoji">🎉</div>
                        <p>当前条件下没有错题，继续保持！去考试大厅挑战一场新的考试吧。</p>
                        <a class="btn btn-primary" href="${ctx}/exam/hall">前往考试大厅</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="analysis-list">
                        <c:forEach items="${page.list}" var="w" varStatus="st">
                            <article class="q-card">
                                <div class="q-head">
                                    <span class="q-no">${(page.pageNum - 1) * page.pageSize + st.index + 1}</span>
                                    <span class="q-type">${w.typeName}</span>
                                    <span class="badge badge-blue">${fn:escapeXml(w.subjectName)}</span>
                                    <span class="badge badge-warn">答错 ${w.wrongTimes} 次</span>
                                    <span class="q-state" style="color:var(--muted);font-weight:500">最近答错：<fmt:formatDate value="${w.lastTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                                </div>
                                <div class="q-content" style="font-weight:600;margin-bottom:14px">${fn:escapeXml(w.content)}</div>
                                <c:choose>
                                    <c:when test="${w.type == 1 || w.type == 2}">
                                        <div class="opts ro">
                                            <c:forEach items="${w.optionList}" var="opt" varStatus="os">
                                                <c:set var="letter" value="${fn:substring('ABCDEFGH', os.index, os.index + 1)}"/>
                                                <div class="opt ${fn:contains(w.answer, letter) ? 'opt-correct' : ''}">
                                                    <span class="opt-key">${letter}</span>
                                                    <span class="opt-text">${fn:escapeXml(opt)}</span>
                                                    <c:if test="${fn:contains(w.answer, letter)}"><span class="opt-tag">正确答案</span></c:if>
                                                </div>
                                            </c:forEach>
                                        </div>
                                        <div class="ans-grid mt-16">
                                            <div class="ans-box ok">
                                                <span class="ans-label">正确答案</span>
                                                <span class="ans-val">${w.answer}</span>
                                            </div>
                                            <div class="ans-box">
                                                <span class="ans-label">难度</span>
                                                <span class="ans-val">${w.difficultyName}</span>
                                            </div>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="ans-box plain ok">
                                            <span class="ans-label">正确答案</span>
                                            <span class="ans-val">${fn:escapeXml(w.answer)}</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${not empty w.analysis}">
                                    <div class="solution">
                                        <b>💡 答案解析：</b>${fn:escapeXml(w.analysis)}
                                    </div>
                                </c:if>
                                <div class="flex-between mt-16">
                                    <span class="muted" style="font-size:12.5px">难度：${w.difficultyName} · 来自题库 #${w.questionId}</span>
                                    <form method="post" action="${ctx}/my/wrong" data-confirm="确定已经掌握这道题并移出错题本吗？">
                                        <input type="hidden" name="id" value="${w.id}">
                                        <input type="hidden" name="page" value="${page.pageNum}">
                                        <input type="hidden" name="subjectId" value="${subjectId}">
                                        <button type="submit" class="btn btn-danger-ghost btn-xs">已掌握，移出错题本</button>
                                    </form>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                    <div class="card">
                        <%@ include file="../common/pager.jsp" %>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>
<%@ include file="../common/footer.jsp" %>
