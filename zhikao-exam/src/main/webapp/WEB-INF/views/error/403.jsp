<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>403 无权访问 - 智考在线考试系统</title>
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
        <div class="code">403</div>
        <h2>抱歉，你没有权限访问该页面</h2>
        <p>管理后台仅限管理员账号访问，考生只能查看属于自己的答卷与成绩数据。</p>
        <div class="ops">
            <a class="btn btn-primary" href="${ctx}/home">返回首页</a>
            <a class="btn btn-ghost" href="${ctx}/exam/hall">进入考试大厅</a>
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
