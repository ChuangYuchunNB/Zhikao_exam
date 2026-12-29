package com.zhikao.servlet;

import com.zhikao.common.PageResult;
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
 * 前台考试公告列表 Servlet：支持分类切换、关键字搜索与分页。
 */
@WebServlet("/notice/list")
public class NoticeListServlet extends HttpServlet {

    private final NoticeService noticeService = new NoticeServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        String category = WebUtil.trim(req.getParameter("category"));
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<Notice> page = noticeService.findPage(keyword, category, 1, pageNum, 6);
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("category", category);
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/notice/list?keyword=").append(WebUtil.urlEncode(keyword));
        if (!category.isEmpty()) {
            baseUrl.append("&category=").append(WebUtil.urlEncode(category));
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("active", "notice");
        req.setAttribute("pageTitle", "考试公告");
        req.getRequestDispatcher("/WEB-INF/views/notice/list.jsp").forward(req, resp);
    }
}
