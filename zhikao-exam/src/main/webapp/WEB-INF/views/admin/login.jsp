<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>管理员登录 - 智考在线考试系统</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
    <style>
        body.admin-login-body { min-height: 100vh; background: radial-gradient(circle at 15% 15%, #2f54eb 0%, transparent 42%), radial-gradient(circle at 85% 80%, #3e63f0 0%, transparent 40%), #0b1440; display: flex; align-items: center; justify-content: center; padding: 30px 16px; }
        .admin-login-wrap { width: min(440px, 100%); }
        .admin-login-card { background: #fff; border-radius: 22px; padding: 34px 36px 28px; box-shadow: 0 30px 80px rgba(0, 0, 0, .42); }
        .al-head { display: flex; align-items: center; gap: 12px; margin-bottom: 22px; }
        .al-head .logo-mark { width: 46px; height: 46px; font-size: 22px; border-radius: 14px; }
        .al-head strong { display: block; font-size: 20px; font-weight: 800; letter-spacing: .5px; }
        .al-head small { color: var(--muted); font-size: 12.5px; letter-spacing: .5px; }
        .al-foot { display: flex; align-items: center; justify-content: space-between; margin-top: 18px; font-size: 12.5px; color: var(--muted); }
        .al-foot a { color: var(--primary); font-weight: 600; }
        .al-copy { text-align: center; color: rgba(255, 255, 255, .55); font-size: 12.5px; margin-top: 22px; letter-spacing: .5px; }
    </style>
</head>
<body class="admin-login-body" data-ctx="${ctx}">
<div class="admin-login-wrap">
    <div class="admin-login-card">
        <div class="al-head">
            <span class="logo-mark">智</span>
            <div><strong>智考后台管理系统</strong><small>在线考试系统 · 管理员登录</small></div>
        </div>
        <c:if test="${not empty msg}">
            <div class="alert">${fn:escapeXml(msg)}</div>
        </c:if>
        <form method="post" action="${ctx}/login">
            <input type="hidden" name="from" value="admin">
            <div class="form-group">
                <label>管理员账号</label>
                <input type="text" name="username" placeholder="请输入管理员账号" value="${fn:escapeXml(username)}" required autofocus>
            </div>
            <div class="form-group">
                <label>登录密码</label>
                <input type="password" name="password" placeholder="请输入登录密码" required>
            </div>
            <div class="form-group">
                <label>图形验证码</label>
                <div class="captcha-row">
                    <input type="text" name="captcha" placeholder="请输入右侧验证码" maxlength="4" autocomplete="off" required>
                    <img class="captcha-img" id="captchaImg" src="${ctx}/captcha" alt="验证码" title="点击刷新验证码">
                </div>
            </div>
            <button type="submit" class="btn btn-primary btn-lg btn-block">登 录 后 台</button>
        </form>
        <div class="auth-demo">演示管理员账号：<b>admin</b> / 初始密码：<b>123456</b></div>
        <div class="al-foot">
            <a href="${ctx}/home">← 返回前台首页</a>
            <span>仅限教务管理员与教师使用</span>
        </div>
    </div>
    <p class="al-copy">© 2026 智考在线考试系统 · 贵阳信息科技学院 信息工程学院</p>
</div>
<script>
    document.getElementById('captchaImg').addEventListener('click', function () {
        this.src = '${ctx}/captcha?t=' + Date.now();
    });
</script>
</body>
</html>
