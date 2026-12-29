package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.Exam;
import com.zhikao.entity.ExamRecord;
import com.zhikao.entity.Question;
import com.zhikao.entity.User;
import com.zhikao.service.ExamService;
import com.zhikao.service.RecordService;
import com.zhikao.service.impl.ExamServiceImpl;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 在线答题页 Servlet：校验答卷归属与状态，超时则自动收卷，正常则渲染试卷。
 */
@WebServlet("/exam/paper")
public class ExamPaperServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();
    private final ExamService examService = new ExamServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        try {
            ExamRecord record = recordService.getOwnedRecord(id, loginUser.getId(), false);
            if (record.getStatus() == null || record.getStatus() != 0) {
                resp.sendRedirect(req.getContextPath() + "/exam/result?id=" + id);
                return;
            }
            long remain = recordService.remainingSeconds(record);
            if (remain <= 0) {
                recordService.submitExam(id, loginUser.getId(), null, true);
                resp.sendRedirect(req.getContextPath() + "/exam/result?id=" + id);
                return;
            }
            Exam exam = examService.getById(record.getExamId());
            List<Question> questions = recordService.buildPaperQuestions(record);
            req.setAttribute("exam", exam);
            req.setAttribute("record", record);
            req.setAttribute("questions", questions);
            req.setAttribute("remainSeconds", remain);
            req.setAttribute("pageTitle", exam.getTitle() + " - 在线答题");
            req.getRequestDispatcher("/WEB-INF/views/exam/paper.jsp").forward(req, resp);
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, "/my/records", e.getMessage());
        }
    }
}
