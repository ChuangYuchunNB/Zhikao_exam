package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.Exam;
import com.zhikao.entity.ExamBehavior;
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
 * 成绩与解析 Servlet：展示总分、客观/主观得分、及格状态、逐题作答对比与行为记录。
 */
@WebServlet("/exam/result")
public class ExamResultServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();
    private final ExamService examService = new ExamServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        try {
            ExamRecord record = recordService.getOwnedRecord(id, loginUser.getId(), loginUser.isAdmin());
            if (record.getStatus() != null && record.getStatus() == 0) {
                resp.sendRedirect(req.getContextPath() + "/exam/paper?id=" + id);
                return;
            }
            Exam exam = examService.getById(record.getExamId());
            List<Question> questions = recordService.buildResultQuestions(record);
            List<ExamBehavior> behaviors = recordService.listBehaviors(id);
            boolean canViewAnswer = loginUser.isAdmin()
                    || (exam != null && exam.getShowAnswer() != null && exam.getShowAnswer() == 1);
            req.setAttribute("record", record);
            req.setAttribute("exam", exam);
            req.setAttribute("questions", questions);
            req.setAttribute("behaviors", behaviors);
            req.setAttribute("canViewAnswer", canViewAnswer);
            req.setAttribute("active", "records");
            req.setAttribute("pageTitle", "成绩与解析");
            req.getRequestDispatcher("/WEB-INF/views/exam/result.jsp").forward(req, resp);
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, "/my/records", e.getMessage());
        }
    }
}
