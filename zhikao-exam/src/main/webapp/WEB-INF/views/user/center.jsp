<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="../common/header.jsp" %>
<main class="container">
    <div class="uc-layout">
        <%@ include file="../common/user_sidebar.jsp" %>
        <div class="uc-main">
            <div class="uc-head">
                <h2>个人中心</h2>
                <p>管理你的个人资料与登录密码，保持信息准确以便接收考试与成绩通知</p>
            </div>

            <div class="stat-mini-grid">
                <div class="stat-mini">
                    <span class="ico">📋</span>
                    <div><b>${recordCount}</b><span>考试记录（含进行中）</span></div>
                </div>
                <div class="stat-mini">
                    <span class="ico">📕</span>
                    <div><b>${wrongCount}</b><span>错题本题目数</span></div>
                </div>
                <div class="stat-mini">
                    <span class="ico">🔔</span>
                    <div><b>${unreadCount}</b><span>未读站内消息</span></div>
                </div>
            </div>

            <div class="card">
                <div class="card-head">
                    <h3>👤 基本资料</h3>
                    <span class="sub">登录账号与学号不可自行修改，如需变更请联系教务处</span>
                </div>
                <div class="card-body">
                    <form method="post" action="${ctx}/user/center">
                        <input type="hidden" name="action" value="profile">
                        <div class="form-row">
                            <div class="form-group">
                                <label>登录账号</label>
                                <input type="text" value="${fn:escapeXml(user.username)}" readonly>
                            </div>
                            <div class="form-group">
                                <label>学号</label>
                                <input type="text" value="${empty user.studentNo ? '—' : fn:escapeXml(user.studentNo)}" readonly>
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>真实姓名<span class="req">*</span></label>
                                <input type="text" name="realName" value="${fn:escapeXml(user.realName)}" required>
                            </div>
                            <div class="form-group">
                                <label>账号角色</label>
                                <input type="text" value="${user.roleName}" readonly>
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>学院</label>
                                <input type="text" name="college" value="${fn:escapeXml(user.college)}" placeholder="如：信息工程学院">
                            </div>
                            <div class="form-group">
                                <label>专业</label>
                                <input type="text" name="major" value="${fn:escapeXml(user.major)}" placeholder="如：计算机科学与技术">
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>手机号</label>
                                <input type="text" name="phone" value="${fn:escapeXml(user.phone)}" placeholder="用于接收考试提醒">
                            </div>
                            <div class="form-group">
                                <label>邮箱</label>
                                <input type="email" name="email" value="${fn:escapeXml(user.email)}" placeholder="如 zhangsan@stu.zhikao.edu.cn">
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary">保存资料</button>
                    </form>
                </div>
            </div>

            <div class="card">
                <div class="card-head">
                    <h3>🔒 修改密码</h3>
                    <span class="sub">密码长度 6~20 位，建议使用字母与数字组合</span>
                </div>
                <div class="card-body">
                    <form method="post" action="${ctx}/user/center" id="pwdForm">
                        <input type="hidden" name="action" value="password">
                        <div class="form-row cols3">
                            <div class="form-group">
                                <label>原密码<span class="req">*</span></label>
                                <input type="password" name="oldPassword" placeholder="请输入当前密码" required>
                            </div>
                            <div class="form-group">
                                <label>新密码<span class="req">*</span></label>
                                <input type="password" name="newPassword" id="newPwd" placeholder="6~20 位新密码" required>
                            </div>
                            <div class="form-group">
                                <label>确认新密码<span class="req">*</span></label>
                                <input type="password" name="confirmPassword" id="confirmPwd" placeholder="请再次输入新密码" required>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary">修改密码</button>
                        <span class="muted" style="margin-left:10px;font-size:12.5px">修改成功后当前登录状态保持有效</span>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>
<script>
    document.getElementById('pwdForm').addEventListener('submit', function (e) {
        var a = document.getElementById('newPwd').value;
        var b = document.getElementById('confirmPwd').value;
        if (a !== b) {
            e.preventDefault();
            alert('两次输入的新密码不一致，请重新输入');
        }
    });
</script>
<%@ include file="../common/footer.jsp" %>
