package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.Question;
import com.zhikao.service.QuestionService;
import com.zhikao.service.SubjectService;
import com.zhikao.service.impl.QuestionServiceImpl;
import com.zhikao.service.impl.SubjectServiceImpl;
import com.zhikao.util.JsonUtil;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台题库管理 Servlet：多条件分页检索、新增/编辑题目（支持动态选项）与删除。
 */
@WebServlet("/admin/questions")
public class AdminQuestionServlet extends HttpServlet {

    private final QuestionService questionService = new QuestionServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer subjectId = WebUtil.parseInt(req.getParameter("subjectId"), null);
        Integer type = WebUtil.parseInt(req.getParameter("type"), null);
        Integer difficulty = WebUtil.parseInt(req.getParameter("difficulty"), null);
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<Question> page = questionService.findPage(subjectId, type, difficulty, keyword, pageNum, 8);
        req.setAttribute("page", page);
        req.setAttribute("subjects", subjectService.listAll());
        req.setAttribute("subjectId", subjectId);
        req.setAttribute("type", type);
        req.setAttribute("difficulty", difficulty);
        req.setAttribute("keyword", keyword);
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/admin/questions?keyword=").append(WebUtil.urlEncode(keyword));
        if (subjectId != null) {
            baseUrl.append("&subjectId=").append(subjectId);
        }
        if (type != null) {
            baseUrl.append("&type=").append(type);
        }
        if (difficulty != null) {
            baseUrl.append("&difficulty=").append(difficulty);
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("adminActive", "questions");
        req.setAttribute("pageTitle", "题库管理");
        req.getRequestDispatcher("/WEB-INF/views/admin/questions.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = WebUtil.trim(req.getParameter("action"));
        String page = WebUtil.trim(req.getParameter("page"));
        String back = "/admin/questions" + (page.isEmpty() ? "" : "?page=" + page);
        try {
            if ("save".equals(action)) {
                Question q = new Question();
                q.setId(WebUtil.parseInt(req.getParameter("id"), null));
                q.setSubjectId(WebUtil.parseInt(req.getParameter("subjectId"), null));
                q.setType(WebUtil.parseInt(req.getParameter("type"), null));
                q.setDifficulty(WebUtil.parseInt(req.getParameter("difficulty"), null));
                q.setContent(req.getParameter("content"));
                q.setAnswer(req.getParameter("answer"));
                q.setAnalysis(req.getParameter("analysis"));
                q.setScore(WebUtil.parseDecimal(req.getParameter("score")));
                q.setStatus(WebUtil.parseInt(req.getParameter("status"), 1));
                String[] opts = req.getParameterValues("option");
                if (opts != null) {
                    List<String> list = new ArrayList<>();
                    for (String o : opts) {
                        list.add(o == null ? "" : o);
                    }
                    try {
                        q.setOptions(JsonUtil.mapper().writeValueAsString(list));
                    } catch (Exception ex) {
                        throw new BusinessException("选项格式不正确");
                    }
                }
                boolean isNew = q.getId() == null;
                questionService.save(q);
                WebUtil.redirectWithMsg(req, resp, back, isNew ? "题目新增成功" : "题目修改成功");
            } else if ("delete".equals(action)) {
                questionService.delete(WebUtil.parseInt(req.getParameter("id"), null));
                WebUtil.redirectWithMsg(req, resp, back, "题目已删除");
            } else {
                resp.sendRedirect(req.getContextPath() + back);
            }
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, back, e.getMessage());
        }
    }
}
