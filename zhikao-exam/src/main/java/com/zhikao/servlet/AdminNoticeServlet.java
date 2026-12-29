package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.Notice;
import com.zhikao.entity.User;
import com.zhikao.service.NoticeService;
import com.zhikao.service.impl.NoticeServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台公告管理 Servlet：发布、编辑、置顶、隐藏与删除公告。
 */
@WebServlet("/admin/notices")
public class AdminNoticeServlet extends HttpServlet {

    private final NoticeService noticeService = new NoticeServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        String category = WebUtil.trim(req.getParameter("category"));
        Integer status = WebUtil.parseInt(req.getParameter("status"), null);
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<Notice> page = noticeService.findPage(keyword, category, status, pageNum, 8);
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("category", category);
        req.setAttribute("status", status);
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/admin/notices?keyword=").append(WebUtil.urlEncode(keyword));
        if (!category.isEmpty()) {
            baseUrl.append("&category=").append(WebUtil.urlEncode(category));
        }
        if (status != null) {
            baseUrl.append("&status=").append(status);
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("adminActive", "notices");
        req.setAttribute("pageTitle", "公告管理");
        req.getRequestDispatcher("/WEB-INF/views/admin/notices.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        String action = WebUtil.trim(req.getParameter("action"));
        String page = WebUtil.trim(req.getParameter("page"));
        String back = "/admin/notices" + (page.isEmpty() ? "" : "?page=" + page);
        try {
            if ("save".equals(action)) {
                Notice notice = new Notice();
                notice.setId(WebUtil.parseInt(req.getParameter("id"), null));
                notice.setTitle(req.getParameter("title"));
                notice.setCategory(req.getParameter("category"));
                notice.setContent(req.getParameter("content"));
                notice.setTop(WebUtil.parseInt(req.getParameter("top"), 0));
                notice.setStatus(WebUtil.parseInt(req.getParameter("status"), 1));
                notice.setCreateBy(loginUser.getId());
                boolean isNew = notice.getId() == null;
                noticeService.save(notice);
                WebUtil.redirectWithMsg(req, resp, back, isNew ? "公告发布成功" : "公告修改成功");
            } else if ("delete".equals(action)) {
                noticeService.delete(WebUtil.parseInt(req.getParameter("id"), null));
                WebUtil.redirectWithMsg(req, resp, back, "公告已删除");
            } else {
                resp.sendRedirect(req.getContextPath() + back);
            }
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, back, e.getMessage());
        }
    }
}
