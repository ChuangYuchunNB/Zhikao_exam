package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.User;
import com.zhikao.service.UserService;
import com.zhikao.service.impl.UserServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台用户管理 Servlet：分页检索、新增、编辑、启用/禁用与重置密码。
 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private final UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        String role = WebUtil.trim(req.getParameter("role"));
        Integer status = WebUtil.parseInt(req.getParameter("status"), null);
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<User> page = userService.findPage(keyword, role, status, pageNum, 8);
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("role", role);
        req.setAttribute("status", status);
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/admin/users?keyword=").append(WebUtil.urlEncode(keyword));
        if (!role.isEmpty()) {
            baseUrl.append("&role=").append(WebUtil.urlEncode(role));
        }
        if (status != null) {
            baseUrl.append("&status=").append(status);
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("adminActive", "users");
        req.setAttribute("pageTitle", "用户管理");
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = WebUtil.trim(req.getParameter("action"));
        String page = WebUtil.trim(req.getParameter("page"));
        String back = "/admin/users" + (page.isEmpty() ? "" : "?page=" + page);
        try {
            if ("add".equals(action)) {
                User user = new User();
                user.setUsername(req.getParameter("username"));
                user.setRealName(req.getParameter("realName"));
                user.setRole(req.getParameter("role"));
                user.setStudentNo(req.getParameter("studentNo"));
                user.setCollege(req.getParameter("college"));
                user.setMajor(req.getParameter("major"));
                user.setPhone(req.getParameter("phone"));
                user.setEmail(req.getParameter("email"));
                userService.addByAdmin(user, req.getParameter("password"));
                WebUtil.redirectWithMsg(req, resp, back, "用户新增成功");
            } else if ("edit".equals(action)) {
                User user = new User();
                user.setId(WebUtil.parseInt(req.getParameter("id"), null));
                user.setRealName(req.getParameter("realName"));
                user.setRole(req.getParameter("role"));
                user.setStudentNo(req.getParameter("studentNo"));
                user.setCollege(req.getParameter("college"));
                user.setMajor(req.getParameter("major"));
                user.setPhone(req.getParameter("phone"));
                user.setEmail(req.getParameter("email"));
                userService.updateByAdmin(user);
                WebUtil.redirectWithMsg(req, resp, back, "用户信息已更新");
            } else if ("toggle".equals(action)) {
                userService.toggleStatus(WebUtil.parseInt(req.getParameter("id"), null));
                WebUtil.redirectWithMsg(req, resp, back, "用户状态已更新");
            } else if ("reset".equals(action)) {
                userService.resetPassword(WebUtil.parseInt(req.getParameter("id"), null));
                WebUtil.redirectWithMsg(req, resp, back, "密码已重置为 123456");
            } else {
                resp.sendRedirect(req.getContextPath() + back);
            }
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, back, e.getMessage());
        }
    }
}
