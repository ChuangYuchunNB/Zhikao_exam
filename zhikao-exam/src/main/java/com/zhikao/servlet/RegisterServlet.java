package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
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
 * 学生注册 Servlet。
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (WebUtil.getLoginUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = new User();
        user.setUsername(req.getParameter("username"));
        user.setPassword(req.getParameter("password"));
        user.setRealName(req.getParameter("realName"));
        user.setStudentNo(req.getParameter("studentNo"));
        user.setCollege(req.getParameter("college"));
        user.setMajor(req.getParameter("major"));
        user.setPhone(req.getParameter("phone"));
        user.setEmail(req.getParameter("email"));
        try {
            userService.register(user);
            WebUtil.redirectWithMsg(req, resp, "/login", "注册成功，请使用新账号登录");
        } catch (BusinessException e) {
            req.setAttribute("msg", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }
}
