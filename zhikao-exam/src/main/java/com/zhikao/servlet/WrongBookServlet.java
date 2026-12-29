package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.User;
import com.zhikao.entity.WrongQuestion;
import com.zhikao.service.SubjectService;
import com.zhikao.service.WrongQuestionService;
import com.zhikao.service.impl.SubjectServiceImpl;
import com.zhikao.service.impl.WrongQuestionServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 错题本 Servlet：按科目筛选复习，支持移除已掌握的错题。
 */
@WebServlet("/my/wrong")
public class WrongBookServlet extends HttpServlet {

    private final WrongQuestionService wrongQuestionService = new WrongQuestionServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        Integer subjectId = WebUtil.parseInt(req.getParameter("subjectId"), null);
        PageResult<WrongQuestion> page = wrongQuestionService.findPage(loginUser.getId(), subjectId, pageNum, 5);
        req.setAttribute("page", page);
        req.setAttribute("subjects", subjectService.listActive());
        req.setAttribute("subjectId", subjectId);
        req.setAttribute("wrongCount", wrongQuestionService.count(loginUser.getId()));
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/my/wrong?subjectId=");
        baseUrl.append(subjectId == null ? "" : subjectId);
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("userActive", "wrong");
        req.setAttribute("pageTitle", "错题本");
        req.getRequestDispatcher("/WEB-INF/views/user/wrong.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        String page = WebUtil.trim(req.getParameter("page"));
        String subjectId = WebUtil.trim(req.getParameter("subjectId"));
        String back = "/my/wrong?page=" + (page.isEmpty() ? "1" : page) + (subjectId.isEmpty() ? "" : "&subjectId=" + subjectId);
        try {
            wrongQuestionService.remove(id, loginUser.getId());
            WebUtil.redirectWithMsg(req, resp, back, "已从错题本移除该题");
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, back, e.getMessage());
        }
    }
}
