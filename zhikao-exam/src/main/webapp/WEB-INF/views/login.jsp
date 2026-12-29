<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/taglib.jsp" %>
<c:set var="pageTitle" value="用户登录"/>
<%@ include file="common/header.jsp" %>
<main class="container auth-wrap">
    <div class="auth-card">
        <div class="auth-brand">
            <a class="logo" href="${ctx}/home">
                <span class="logo-mark">智</span>
                <span class="logo-text"><strong>智考</strong><small>在线考试系统</small></span>
            </a>
            <h2>诚信应考<br>从容作答每一场考试</h2>
            <p>智考在线考试系统为同学们提供稳定的在线作答环境，为教师提供高效的组卷、阅卷与考务监控能力。</p>
            <div class="points">
                <div><span class="dot">✓</span><span>每 30 秒自动保存作答进度，意外断网也不丢失答案</span></div>
                <div><span class="dot">✓</span><span>切屏与离开页面行为实时记录，守护在线考试公平</span></div>
                <div><span class="dot">✓</span><span>客观题交卷即出分，逐题解析与错题本助力复习</span></div>
            </div>
        </div>
        <div class="auth-form">
            <h2>欢迎登录</h2>
            <p class="sub">还没有账号？<a href="${ctx}/register">立即注册学生账号</a></p>
            <c:if test="${not empty msg}">
                <div class="alert">${fn:escapeXml(msg)}</div>
            </c:if>
            <form method="post" action="${ctx}/login">
                <div class="form-group">
                    <label>登录账号</label>
                    <input type="text" name="username" placeholder="请输入账号" value="${fn:escapeXml(empty username ? cookie.rememberUsername.value : username)}" required autofocus>
                </div>
                <div class="form-group">
                    <label>登录密码</label>
                    <input type="password" name="password" placeholder="请输入密码" required>
                </div>
                <div class="form-group">
                    <label>图形验证码</label>
                    <div class="captcha-row">
                        <input type="text" name="captcha" placeholder="请输入右侧验证码" maxlength="4" autocomplete="off" required>
                        <img class="captcha-img" id="captchaImg" src="${ctx}/captcha" alt="验证码" title="点击刷新验证码">
                    </div>
                </div>
                <div class="check-row">
                    <label><input type="checkbox" name="remember" value="1" ${not empty param.username or not empty cookie.rememberUsername.value ? 'checked' : ''}>记住账号</label>
                    <a href="${ctx}/admin/login">管理员入口 →</a>
                </div>
                <button type="submit" class="btn btn-primary btn-lg btn-block">登 录</button>
            </form>
            <div class="auth-demo">
                <b>演示账号（密码均为 123456）</b><br>
                学生：zonghua（宗华）、liming（李明）、wangfang（王芳）、chenchen（陈晨）<br>
                管理员：admin（登录后进入管理后台）
            </div>
        </div>
    </div>
</main>
<script>
    document.getElementById('captchaImg').addEventListener('click', function () {
        this.src = '${ctx}/captcha?t=' + Date.now();
    });
</script>
<%@ include file="common/footer.jsp" %>
