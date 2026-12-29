<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<footer class="site-footer">
    <div class="container">
        <div class="footer-grid">
            <div class="footer-brand">
                <a class="logo" href="${ctx}/home">
                    <span class="logo-mark">智</span>
                    <span class="logo-text"><strong>智考</strong><small>在线考试系统</small></span>
                </a>
                <p>智考在线考试系统面向高校课程考核场景，提供在线组卷、限时答题、客观题自动判分、主观题阅卷与异常行为监测等一体化考务服务。</p>
            </div>
            <div class="footer-col">
                <h5>快捷入口</h5>
                <a href="${ctx}/home">首页</a>
                <a href="${ctx}/exam/hall">考试大厅</a>
                <a href="${ctx}/notice/list">考试公告</a>
            </div>
            <div class="footer-col">
                <h5>考生服务</h5>
                <a href="${ctx}/my/records">我的考试</a>
                <a href="${ctx}/my/wrong">错题本</a>
                <a href="${ctx}/notification/list">站内消息</a>
                <a href="${ctx}/user/center">个人中心</a>
            </div>
            <div class="footer-col">
                <h5>联系我们</h5>
                <p>贵阳信息科技学院 · 信息工程学院</p>
                <p>邮箱：admin@zhikao.edu.cn</p>
                <p>电话：0851-88880001</p>
            </div>
        </div>
        <div class="footer-bottom">
            <span>© 2026 智考在线考试系统 · JavaWeb 课程设计作品</span>
            <span>当前在线 ${empty applicationScope.onlineCount ? 0 : applicationScope.onlineCount} 人 · 诚信考试，从我做起</span>
        </div>
    </div>
</footer>
<c:if test="${not empty param.msg}">
    <div class="flash" id="flash">${fn:escapeXml(param.msg)}</div>
</c:if>
<script src="${ctx}/static/js/app.js"></script>
</body>
</html>
