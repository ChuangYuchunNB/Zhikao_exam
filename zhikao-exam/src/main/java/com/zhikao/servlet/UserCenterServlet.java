package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.User;
import com.zhikao.service.RecordService;
import com.zhikao.service.UserService;
import com.zhikao.service.WrongQuestionService;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.service.impl.UserServiceImpl;
import com.zhikao.service.impl.WrongQuestionServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 个人中心 Servlet：查看与修改个人资料、修改登录密码。
 */
@WebServlet("/user/center")
public class UserCenterServlet extends HttpServlet {

    private final UserService userService = new UserServiceImpl();
    private final RecordService recordService = new RecordServiceImpl();
    private final WrongQuestionService wrongQuestionService = new WrongQuestionServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        User user = userService.getById(loginUser.getId());
        req.setAttribute("user", user);
        req.setAttribute("recordCount", recordService.findMyRecords(loginUser.getId(), 1).getTotal());
        req.setAttribute("wrongCount", wrongQuestionService.count(loginUser.getId()));
        req.setAttribute("userActive", "profile");
        req.setAttribute("pageTitle", "个人中心");
        req.getRequestDispatcher("/WEB-INF/views/user/center.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        String action = WebUtil.trim(req.getParameter("action"));
        try {
            if ("password".equals(action)) {
                userService.changePassword(loginUser.getId(),
                        req.getParameter("oldPassword"), req.getParameter("newPassword"), req.getParameter("confirmPassword"));
                WebUtil.redirectWithMsg(req, resp, "/user/center", "密码修改成功，请牢记新密码");
            } else {
                userService.updateProfile(loginUser.getId(), req.getParameter("realName"), req.getParameter("college"),
                        req.getParameter("major"), req.getParameter("phone"), req.getParameter("email"));
                HttpSession session = req.getSession();
                session.setAttribute(WebUtil.SESSION_USER, userService.getById(loginUser.getId()));
                WebUtil.redirectWithMsg(req, resp, "/user/center", "个人资料已保存");
            }
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, "/user/center", e.getMessage());
        }
    }
}
