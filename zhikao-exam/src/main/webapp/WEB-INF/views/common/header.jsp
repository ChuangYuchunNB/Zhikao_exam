<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty pageTitle ? '智考在线考试系统' : pageTitle} - 智考在线考试系统</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body data-ctx="${ctx}">
<header class="site-header">
    <div class="container header-inner">
        <a class="logo" href="${ctx}/home">
            <span class="logo-mark">智</span>
            <span class="logo-text"><strong>智考</strong><small>在线考试系统</small></span>
        </a>
        <nav class="main-nav">
            <a class="${active == 'home' ? 'active' : ''}" href="${ctx}/home">首页</a>
            <a class="${active == 'hall' ? 'active' : ''}" href="${ctx}/exam/hall">考试大厅</a>
            <a class="${active == 'notice' ? 'active' : ''}" href="${ctx}/notice/list">考试公告</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a class="${active == 'records' ? 'active' : ''}" href="${ctx}/my/records">我的考试</a>
            </c:if>
        </nav>
        <div class="header-actions">
            <c:choose>
                <c:when test="${empty sessionScope.loginUser}">
                    <a class="btn btn-ghost btn-sm" href="${ctx}/login">登录</a>
                    <a class="btn btn-primary btn-sm" href="${ctx}/register">注册</a>
                </c:when>
                <c:otherwise>
                    <a class="icon-btn" href="${ctx}/notification/list" title="站内消息">🔔
                        <c:if test="${unreadCount > 0}"><span class="badge-dot">${unreadCount > 99 ? '99+' : unreadCount}</span></c:if>
                    </a>
                    <div class="user-menu">
                        <a class="user-trigger" href="javascript:void(0)">
                            <span class="avatar">${fn:substring(sessionScope.loginUser.realName, 0, 1)}</span>
                            <span class="name"><c:out value="${sessionScope.loginUser.realName}"/></span>
                            <span class="caret">▾</span>
                        </a>
                        <div class="user-dropdown">
                            <div class="dd-head">
                                <strong><c:out value="${sessionScope.loginUser.realName}"/></strong>
                                <small>@${sessionScope.loginUser.username}<c:if test="${not empty sessionScope.loginUser.studentNo}"> · ${sessionScope.loginUser.studentNo}</c:if></small>
                            </div>
                            <a href="${ctx}/user/center">👤 个人中心</a>
                            <a href="${ctx}/my/records">📋 我的考试</a>
                            <a href="${ctx}/my/wrong">📕 错题本</a>
                            <a href="${ctx}/notification/list">🔔 站内消息</a>
                            <c:if test="${sessionScope.loginUser.admin}">
                                <a href="${ctx}/admin/dashboard">🛠 管理后台</a>
                            </c:if>
                            <div class="divider"></div>
                            <a href="${ctx}/logout">↩ 退出登录</a>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
