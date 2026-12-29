<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/taglib.jsp" %>
<c:set var="pageTitle" value="学生注册"/>
<%@ include file="common/header.jsp" %>
<main class="container auth-wrap">
    <div class="auth-card">
        <div class="auth-brand">
            <a class="logo" href="${ctx}/home">
                <span class="logo-mark">智</span>
                <span class="logo-text"><strong>智考</strong><small>在线考试系统</small></span>
            </a>
            <h2>加入智考<br>开启高效在线学习之旅</h2>
            <p>注册学生账号后，即可在考试大厅查看已发布的考试安排，参加在线考试并查看成绩解析与错题本。</p>
            <div class="points">
                <div><span class="dot">✓</span><span>学号将作为成绩统计与试卷归属的重要标识，请如实填写</span></div>
                <div><span class="dot">✓</span><span>账号信息仅用于课程考核，密码采用 MD5 加盐方式加密存储</span></div>
                <div><span class="dot">✓</span><span>如学号已被占用或信息有误，请联系任课教师或教务处处理</span></div>
            </div>
        </div>
        <div class="auth-form">
            <h2>注册学生账号</h2>
            <p class="sub">已有账号？<a href="${ctx}/login">直接登录</a></p>
            <c:if test="${not empty msg}">
                <div class="alert">${fn:escapeXml(msg)}</div>
            </c:if>
            <form method="post" action="${ctx}/register" id="registerForm">
                <div class="form-row">
                    <div class="form-group">
                        <label>登录账号<span class="req">*</span></label>
                        <input type="text" name="username" placeholder="4~20 位字母、数字或下划线" value="${fn:escapeXml(param.username)}" required>
                    </div>
                    <div class="form-group">
                        <label>真实姓名<span class="req">*</span></label>
                        <input type="text" name="realName" placeholder="请输入真实姓名" value="${fn:escapeXml(param.realName)}" required>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label>学号<span class="req">*</span></label>
                        <input type="text" name="studentNo" placeholder="请输入 8~20 位学号" maxlength="20" value="${fn:escapeXml(param.studentNo)}" required>
                    </div>
                    <div class="form-group">
                        <label>手机号</label>
                        <input type="text" name="phone" placeholder="选填，用于接收考试提醒" value="${fn:escapeXml(param.phone)}">
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label>学院</label>
                        <input type="text" name="college" placeholder="如：信息工程学院" value="${fn:escapeXml(empty param.college ? '信息工程学院' : param.college)}">
                    </div>
                    <div class="form-group">
                        <label>专业</label>
                        <input type="text" name="major" placeholder="如：计算机科学与技术" value="${fn:escapeXml(empty param.major ? '计算机科学与技术' : param.major)}">
                    </div>
                </div>
                <div class="form-group">
                    <label>邮箱</label>
                    <input type="email" name="email" placeholder="选填，如 zhangsan@stu.zhikao.edu.cn" value="${fn:escapeXml(param.email)}">
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label>登录密码<span class="req">*</span></label>
                        <input type="password" name="password" id="regPassword" placeholder="6~20 位密码" required>
                    </div>
                    <div class="form-group">
                        <label>确认密码<span class="req">*</span></label>
                        <input type="password" name="confirmPassword" id="regConfirm" placeholder="请再次输入密码" required>
                    </div>
                </div>
                <button type="submit" class="btn btn-primary btn-lg btn-block">立即注册</button>
            </form>
        </div>
    </div>
</main>
<script>
    document.getElementById('registerForm').addEventListener('submit', function (e) {
        var p = document.getElementById('regPassword').value;
        var c = document.getElementById('regConfirm').value;
        if (p !== c) {
            e.preventDefault();
            alert('两次输入的密码不一致，请重新输入');
        }
    });
</script>
<%@ include file="common/footer.jsp" %>
