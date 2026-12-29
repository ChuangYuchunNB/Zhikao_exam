<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty pageTitle ? '管理后台' : pageTitle} - 智考在线考试系统后台</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body data-ctx="${ctx}">
<div class="admin-shell">
    <aside class="admin-side">
        <a class="admin-logo" href="${ctx}/admin/dashboard">
            <span class="logo-mark">智</span>
            <span><strong>智考后台</strong><small>ONLINE EXAM ADMIN</small></span>
        </a>
        <div class="admin-menu">
            <div class="group">考务总览</div>
            <a class="${adminActive == 'dashboard' ? 'active' : ''}" href="${ctx}/admin/dashboard"><span class="ico">📊</span>数据看板</a>
            <a class="${adminActive == 'monitor' ? 'active' : ''}" href="${ctx}/admin/monitor"><span class="ico">🛰️</span>考务监控</a>
            <div class="group">考务管理</div>
            <a class="${adminActive == 'exams' ? 'active' : ''}" href="${ctx}/admin/exams"><span class="ico">🗂️</span>考试管理</a>
            <a class="${adminActive == 'grades' ? 'active' : ''}" href="${ctx}/admin/grades"><span class="ico">✍️</span>阅卷中心</a>
            <a class="${adminActive == 'records' ? 'active' : ''}" href="${ctx}/admin/records"><span class="ico">🏆</span>成绩管理</a>
            <div class="group">题库建设</div>
            <a class="${adminActive == 'subjects' ? 'active' : ''}" href="${ctx}/admin/subjects"><span class="ico">📚</span>科目管理</a>
            <a class="${adminActive == 'questions' ? 'active' : ''}" href="${ctx}/admin/questions"><span class="ico">📝</span>题库管理</a>
            <div class="group">系统管理</div>
            <a class="${adminActive == 'users' ? 'active' : ''}" href="${ctx}/admin/users"><span class="ico">👥</span>用户管理</a>
            <a class="${adminActive == 'notices' ? 'active' : ''}" href="${ctx}/admin/notices"><span class="ico">📢</span>公告管理</a>
            <div class="group">前台入口</div>
            <a href="${ctx}/home" target="_blank"><span class="ico">🌐</span>查看前台网站</a>
        </div>
        <div class="admin-user">
            <div class="avatar">${fn:substring(sessionScope.loginUser.realName, 0, 1)}</div>
            <div>
                <div class="name"><c:out value="${sessionScope.loginUser.realName}"/></div>
                <div class="sub">${sessionScope.loginUser.roleName}</div>
            </div>
            <a href="${ctx}/logout">退出</a>
        </div>
    </aside>
    <div class="admin-main">
        <header class="admin-top">
            <h2>${pageTitle}</h2>
            <div class="right">
                <span>你好，<c:out value="${sessionScope.loginUser.realName}"/></span>
                <a href="${ctx}/home" target="_blank">前台首页 ↗</a>
            </div>
        </header>
        <div class="admin-content">
