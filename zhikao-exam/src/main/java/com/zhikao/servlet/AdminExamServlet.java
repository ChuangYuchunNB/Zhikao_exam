package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.Exam;
import com.zhikao.service.ExamService;
import com.zhikao.service.SubjectService;
import com.zhikao.service.impl.ExamServiceImpl;
import com.zhikao.service.impl.SubjectServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台考试管理 Servlet：分页检索、发布、结束与删除考试。
 */
@WebServlet("/admin/exams")
public class AdminExamServlet extends HttpServlet {

    private final ExamService examService = new ExamServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        Integer subjectId = WebUtil.parseInt(req.getParameter("subjectId"), null);
        Integer status = WebUtil.parseInt(req.getParameter("status"), null);
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<Exam> page = examService.findPage(keyword, subjectId, status, pageNum, 8);
        req.setAttribute("page", page);
        req.setAttribute("subjects", subjectService.listAll());
        req.setAttribute("keyword", keyword);
        req.setAttribute("subjectId", subjectId);
        req.setAttribute("status", status);
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/admin/exams?keyword=").append(WebUtil.urlEncode(keyword));
        if (subjectId != null) {
            baseUrl.append("&subjectId=").append(subjectId);
        }
        if (status != null) {
            baseUrl.append("&status=").append(status);
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("adminActive", "exams");
        req.setAttribute("pageTitle", "考试管理");
        req.getRequestDispatcher("/WEB-INF/views/admin/exams.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = WebUtil.trim(req.getParameter("action"));
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        String page = WebUtil.trim(req.getParameter("page"));
        String back = "/admin/exams" + (page.isEmpty() ? "" : "?page=" + page);
        try {
            if ("publish".equals(action)) {
                examService.publish(id);
                WebUtil.redirectWithMsg(req, resp, back, "考试已发布，并已向全体学生发送考试提醒");
            } else if ("finish".equals(action)) {
                examService.finish(id);
                WebUtil.redirectWithMsg(req, resp, back, "考试已结束，进行中的答卷已统一收卷");
            } else if ("delete".equals(action)) {
                examService.delete(id);
                WebUtil.redirectWithMsg(req, resp, back, "草稿考试已删除");
            } else {
                resp.sendRedirect(req.getContextPath() + back);
            }
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, back, e.getMessage());
        }
    }
}
