package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.Notice;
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
 * 前台公告详情 Servlet：仅展示已发布公告并累加浏览次数。
 */
@WebServlet("/notice/detail")
public class NoticeDetailServlet extends HttpServlet {

    private final NoticeService noticeService = new NoticeServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        try {
            Notice notice = noticeService.getPublished(id);
            req.setAttribute("notice", notice);
            req.setAttribute("active", "notice");
            req.setAttribute("pageTitle", notice.getTitle());
            req.getRequestDispatcher("/WEB-INF/views/notice/detail.jsp").forward(req, resp);
        } catch (BusinessException e) {
            resp.sendError(404);
        }
    }
}
