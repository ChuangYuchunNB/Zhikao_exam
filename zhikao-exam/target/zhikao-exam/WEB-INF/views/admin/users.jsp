<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<%@ include file="common/admin_header.jsp" %>

<div class="admin-card">
    <form class="admin-toolbar" method="get" action="${ctx}/admin/users">
        <input class="input" type="text" name="keyword" placeholder="账号 / 姓名 / 学号" value="${fn:escapeXml(keyword)}">
        <select name="role">
            <option value="">全部角色</option>
            <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>学生</option>
            <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>管理员</option>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>正常</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>已禁用</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/users">重置</a>
        <span class="spacer"></span>
        <span class="page-info">共 ${page.total} 个用户</span>
        <button type="button" class="btn btn-accent btn-sm" data-modal="user">＋ 新增用户</button>
    </form>
    <div class="table-wrap">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>登录账号</th>
                <th>姓名</th>
                <th>角色</th>
                <th>学号</th>
                <th>学院 / 专业</th>
                <th>联系方式</th>
                <th>状态</th>
                <th>最近登录</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="u">
                <tr>
                    <td class="cell-sub">#${u.id}</td>
                    <td class="cell-strong">${fn:escapeXml(u.username)}</td>
                    <td>${fn:escapeXml(u.realName)}</td>
                    <td>
                        <span class="badge ${u.role == 'ADMIN' ? 'badge-purple' : 'badge-blue'}">${u.roleName}</span>
                    </td>
                    <td>${empty u.studentNo ? '—' : u.studentNo}</td>
                    <td>
                        <div>${empty u.college ? '—' : fn:escapeXml(u.college)}</div>
                        <div class="cell-sub">${empty u.major ? '' : fn:escapeXml(u.major)}</div>
                    </td>
                    <td class="cell-sub">
                        <div>${empty u.phone ? '—' : u.phone}</div>
                        <div>${empty u.email ? '' : fn:escapeXml(u.email)}</div>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${u.status == 1}"><span class="badge badge-green">正常</span></c:when>
                            <c:otherwise><span class="badge badge-red">已禁用</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="cell-sub"><fmt:formatDate value="${u.lastLoginTime}" pattern="MM-dd HH:mm"/></td>
                    <td>
                        <div class="actions">
                            <button type="button" class="btn btn-outline btn-xs" data-modal="user" data-id="${u.id}"
                                    data-username="${fn:escapeXml(u.username)}" data-realname="${fn:escapeXml(u.realName)}"
                                    data-role="${u.role}" data-studentno="${fn:escapeXml(u.studentNo)}"
                                    data-college="${fn:escapeXml(u.college)}" data-major="${fn:escapeXml(u.major)}"
                                    data-phone="${fn:escapeXml(u.phone)}" data-email="${fn:escapeXml(u.email)}">编辑</button>
                            <c:if test="${u.role != 'ADMIN'}">
                                <form method="post" action="${ctx}/admin/users" data-confirm="${u.status == 1 ? '确定禁用该用户吗？禁用后该账号将无法登录系统。' : '确定重新启用该用户吗？'}">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${u.id}">
                                    <input type="hidden" name="page" value="${page.pageNum}">
                                    <button type="submit" class="btn btn-xs ${u.status == 1 ? 'btn-danger-ghost' : 'btn-success-ghost'}">${u.status == 1 ? '禁用' : '启用'}</button>
                                </form>
                            </c:if>
                            <form method="post" action="${ctx}/admin/users" data-confirm="确定将该用户密码重置为 123456 吗？">
                                <input type="hidden" name="action" value="reset">
                                <input type="hidden" name="id" value="${u.id}">
                                <input type="hidden" name="page" value="${page.pageNum}">
                                <button type="submit" class="btn btn-ghost btn-xs">重置密码</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <%@ include file="common/admin_pager.jsp" %>
</div>

<!-- 新增 / 编辑用户弹窗 -->
<dialog class="modal" id="userDialog">
    <form method="post" action="${ctx}/admin/users">
        <input type="hidden" name="action" id="userAction" value="add">
        <input type="hidden" name="id" id="userId" value="">
        <input type="hidden" name="page" value="${page.pageNum}">
        <div class="modal-head">
            <h3 class="modal-title">新增用户</h3>
            <button type="button" class="modal-x" data-close>×</button>
        </div>
        <div class="modal-body">
            <div class="form-row">
                <div class="form-group">
                    <label>登录账号<span class="req">*</span></label>
                    <input type="text" name="username" placeholder="4~20 位字母、数字或下划线" required>
                </div>
                <div class="form-group">
                    <label>真实姓名<span class="req">*</span></label>
                    <input type="text" name="realName" placeholder="请输入真实姓名" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>账号角色<span class="req">*</span></label>
                    <select name="role">
                        <option value="STUDENT">学生</option>
                        <option value="ADMIN">管理员</option>
                    </select>
                </div>
                <div class="form-group" id="userPwdRow">
                    <label>初始密码</label>
                    <input type="text" name="password" placeholder="留空默认 123456">
                    <div class="hint">新增用户时生效，留空则使用默认密码 123456</div>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>学号</label>
                    <input type="text" name="studentNo" placeholder="学生填写，如 24136502949">
                </div>
                <div class="form-group">
                    <label>手机号</label>
                    <input type="text" name="phone" placeholder="选填">
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>学院</label>
                    <input type="text" name="college" placeholder="如：信息工程学院">
                </div>
                <div class="form-group">
                    <label>专业</label>
                    <input type="text" name="major" placeholder="如：计算机科学与技术">
                </div>
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="email" name="email" placeholder="选填">
            </div>
        </div>
        <div class="modal-foot">
            <button type="button" class="btn btn-ghost" data-close>取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
        </div>
    </form>
</dialog>

<%@ include file="common/admin_footer.jsp" %>
