<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<aside class="uc-side">
    <div class="uc-profile">
        <div class="avatar">${fn:substring(sessionScope.loginUser.realName, 0, 1)}</div>
        <div class="nick"><c:out value="${sessionScope.loginUser.realName}"/></div>
        <div class="sub">@${sessionScope.loginUser.username}<c:if test="${not empty sessionScope.loginUser.studentNo}"> · 学号 ${sessionScope.loginUser.studentNo}</c:if></div>
    </div>
    <nav class="uc-nav">
        <a class="${userActive == 'profile' ? 'active' : ''}" href="${ctx}/user/center"><span>👤</span>个人资料</a>
        <a class="${userActive == 'records' ? 'active' : ''}" href="${ctx}/my/records"><span>📋</span>我的考试</a>
        <a class="${userActive == 'wrong' ? 'active' : ''}" href="${ctx}/my/wrong"><span>📕</span>错题本</a>
        <a class="${userActive == 'notification' ? 'active' : ''}" href="${ctx}/notification/list">
            <span>🔔</span>站内消息
            <c:if test="${unreadCount > 0}"><span class="num">${unreadCount}</span></c:if>
        </a>
        <div class="divider"></div>
        <a href="${ctx}/exam/hall"><span>📝</span>去考试大厅</a>
        <a href="${ctx}/notice/list"><span>📢</span>公告中心</a>
    </nav>
</aside>
