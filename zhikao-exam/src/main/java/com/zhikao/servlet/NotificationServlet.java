package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.Notification;
import com.zhikao.entity.User;
import com.zhikao.service.NotificationService;
import com.zhikao.service.impl.NotificationServiceImpl;
import com.zhikao.util.JsonUtil;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 站内消息 Servlet：列表展示、单条已读跳转、全部已读（支持 AJAX）与删除。
 */
@WebServlet(urlPatterns = {"/notification/list", "/notification/read", "/notification/delete"})
public class NotificationServlet extends HttpServlet {

    private final NotificationService notificationService = new NotificationServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (!"/notification/list".equals(path)) {
            resp.sendRedirect(req.getContextPath() + "/notification/list");
            return;
        }
        User loginUser = WebUtil.getLoginUser(req);
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<Notification> page = notificationService.findPage(loginUser.getId(), pageNum, 6);
        req.setAttribute("page", page);
        req.setAttribute("baseUrl", req.getContextPath() + "/notification/list");
        req.setAttribute("userActive", "notification");
        req.setAttribute("pageTitle", "站内消息");
        req.getRequestDispatcher("/WEB-INF/views/user/notifications.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        String path = req.getRequestURI().substring(req.getContextPath().length());
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        if ("/notification/delete".equals(path)) {
            try {
                notificationService.delete(id, loginUser.getId());
                WebUtil.redirectWithMsg(req, resp, "/notification/list", "消息已删除");
            } catch (BusinessException e) {
                WebUtil.redirectWithMsg(req, resp, "/notification/list", e.getMessage());
            }
            return;
        }
        // 标记已读：带 id 为单条已读，否则为全部已读
        if (id != null) {
            notificationService.markRead(id, loginUser.getId());
        } else {
            notificationService.markAllRead(loginUser.getId());
        }
        if (WebUtil.isAjax(req)) {
            JsonUtil.write(resp, JsonUtil.ok(id == null ? "已全部标记为已读" : "已标记为已读"));
            return;
        }
        String to = WebUtil.trim(req.getParameter("to"));
        // 只允许站内相对路径跳转，防止开放重定向
        if (to.startsWith("/") && !to.startsWith("//")) {
            resp.sendRedirect(req.getContextPath() + to);
        } else {
            resp.sendRedirect(req.getContextPath() + "/notification/list");
        }
    }
}
