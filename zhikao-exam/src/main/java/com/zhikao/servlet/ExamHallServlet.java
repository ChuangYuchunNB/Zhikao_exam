package com.zhikao.servlet;

import com.zhikao.common.PageResult;
import com.zhikao.entity.Exam;
import com.zhikao.entity.User;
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
 * 考试大厅 Servlet：展示已发布与已结束的考试，支持关键字、科目与状态筛选。
 */
@WebServlet("/exam/hall")
public class ExamHallServlet extends HttpServlet {

    private final ExamService examService = new ExamServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        Integer subjectId = WebUtil.parseInt(req.getParameter("subjectId"), null);
        String state = WebUtil.trim(req.getParameter("state"));
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        User loginUser = WebUtil.getLoginUser(req);
        Integer userId = loginUser == null ? null : loginUser.getId();

        PageResult<Exam> page = examService.findHall(keyword, subjectId, state, userId, pageNum, 8);
        req.setAttribute("page", page);
        req.setAttribute("subjects", subjectService.listActive());
        req.setAttribute("keyword", keyword);
        req.setAttribute("subjectId", subjectId);
        req.setAttribute("state", state);

        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/exam/hall?keyword=").append(WebUtil.urlEncode(keyword));
        if (subjectId != null) {
            baseUrl.append("&subjectId=").append(subjectId);
        }
        if (!state.isEmpty()) {
            baseUrl.append("&state=").append(WebUtil.urlEncode(state));
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("active", "hall");
        req.setAttribute("pageTitle", "考试大厅");
        req.getRequestDispatcher("/WEB-INF/views/exam/hall.jsp").forward(req, resp);
    }
}
