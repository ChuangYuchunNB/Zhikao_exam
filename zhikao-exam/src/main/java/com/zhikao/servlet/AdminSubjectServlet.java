package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.Subject;
import com.zhikao.service.SubjectService;
import com.zhikao.service.impl.SubjectServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台科目管理 Servlet：新增、编辑、启停与删除科目。
 */
@WebServlet("/admin/subjects")
public class AdminSubjectServlet extends HttpServlet {

    private final SubjectService subjectService = new SubjectServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("subjects", subjectService.listAll());
        req.setAttribute("adminActive", "subjects");
        req.setAttribute("pageTitle", "科目管理");
        req.getRequestDispatcher("/WEB-INF/views/admin/subjects.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = WebUtil.trim(req.getParameter("action"));
        try {
            if ("save".equals(action)) {
                Subject subject = new Subject();
                subject.setId(WebUtil.parseInt(req.getParameter("id"), null));
                subject.setName(req.getParameter("name"));
                subject.setIcon(req.getParameter("icon"));
                subject.setDescription(req.getParameter("description"));
                subject.setSortOrder(WebUtil.parseInt(req.getParameter("sortOrder"), 0));
                subject.setStatus(WebUtil.parseInt(req.getParameter("status"), 1));
                subjectService.save(subject);
                WebUtil.redirectWithMsg(req, resp, "/admin/subjects", "科目已保存");
            } else if ("delete".equals(action)) {
                subjectService.delete(WebUtil.parseInt(req.getParameter("id"), null));
                WebUtil.redirectWithMsg(req, resp, "/admin/subjects", "科目已删除");
            } else if ("toggle".equals(action)) {
                subjectService.toggleStatus(WebUtil.parseInt(req.getParameter("id"), null));
                WebUtil.redirectWithMsg(req, resp, "/admin/subjects", "科目状态已更新");
            } else {
                resp.sendRedirect(req.getContextPath() + "/admin/subjects");
            }
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, "/admin/subjects", e.getMessage());
        }
    }
}
