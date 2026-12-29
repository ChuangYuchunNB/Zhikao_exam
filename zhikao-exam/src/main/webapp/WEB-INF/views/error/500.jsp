<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 系统异常 - 智考在线考试系统</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body>
<header class="site-header">
    <div class="container header-inner">
        <a class="logo" href="${ctx}/home"><span class="logo-mark">智</span><span class="logo-text"><strong>智考</strong><small>在线考试系统</small></span></a>
        <div class="header-actions"><a class="btn btn-ghost btn-sm" href="${ctx}/home">返回首页</a></div>
    </div>
</header>
<main class="container">
    <div class="error-page">
        <div class="code">500</div>
        <h2>服务器开小差了，请稍后再试</h2>
        <p>系统处理请求时出现了异常，如果你的作答进度尚未提交，请稍后重新进入考试继续作答。</p>
        <div class="ops">
            <a class="btn btn-primary" href="${ctx}/home">返回首页</a>
            <a class="btn btn-ghost" href="javascript:history.back()">返回上一页</a>
        </div>
    </div>
</main>
<footer class="site-footer">
    <div class="container">
        <div class="footer-bottom" style="border-top:none"><span>© 2026 智考在线考试系统 · JavaWeb 课程设计作品</span><span>诚信考试，从我做起</span></div>
    </div>
</footer>
</body>
</html>
