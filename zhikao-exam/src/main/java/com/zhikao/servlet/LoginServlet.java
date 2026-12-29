package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.User;
import com.zhikao.service.UserService;
import com.zhikao.service.impl.UserServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 登录 Servlet：校验图形验证码与账号密码（MD5 加盐），成功后写入 Session 并支持记住账号。
 * 管理员登录页（/admin/login）与前台登录页共用本 Servlet，通过 from=admin 区分。
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        if (loginUser != null) {
            resp.sendRedirect(req.getContextPath() + (loginUser.isAdmin() ? "/admin/dashboard" : "/home"));
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.trim(req.getParameter("username"));
        String password = req.getParameter("password");
        String captcha = WebUtil.trim(req.getParameter("captcha"));
        String from = WebUtil.trim(req.getParameter("from"));
        String remember = req.getParameter("remember");
        boolean adminLogin = "admin".equals(from);

        try {
            // 1. 校验图形验证码（一次性使用，校验后立即移除）
            HttpSession session = req.getSession();
            Object expected = session.getAttribute("captchaCode");
            session.removeAttribute("captchaCode");
            if (expected == null) {
                throw new BusinessException("验证码已过期，请点击图片刷新后重试");
            }
            if (!captcha.equalsIgnoreCase(String.valueOf(expected))) {
                throw new BusinessException("验证码错误，请重新输入");
            }
            // 2. 校验账号密码
            User user = userService.login(username, password);
            if (adminLogin && !user.isAdmin()) {
                throw new BusinessException("该账号不是管理员，请使用管理员账号登录");
            }
            // 3. 登录成功：写入 Session（在线人数监听器会监听到该属性）
            session.setAttribute(WebUtil.SESSION_USER, user);
            // 4. 记住账号：写入 Cookie，7 天内有效
            Cookie cookie = new Cookie("rememberUsername", "1".equals(remember) ? URLEncoder.encode(user.getUsername(), "UTF-8") : "");
            cookie.setMaxAge("1".equals(remember) ? 7 * 24 * 60 * 60 : 0);
            cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            resp.addCookie(cookie);
            resp.sendRedirect(req.getContextPath() + (user.isAdmin() ? "/admin/dashboard" : "/home"));
        } catch (BusinessException e) {
            req.setAttribute("msg", e.getMessage());
            req.setAttribute("username", username);
            String view = adminLogin ? "/WEB-INF/views/admin/login.jsp" : "/WEB-INF/views/login.jsp";
            req.getRequestDispatcher(view).forward(req, resp);
        }
    }
}
