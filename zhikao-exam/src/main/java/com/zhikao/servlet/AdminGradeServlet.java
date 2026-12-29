package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.entity.Exam;
import com.zhikao.entity.ExamBehavior;
import com.zhikao.entity.ExamRecord;
import com.zhikao.entity.Question;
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
import java.math.BigDecimal;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阅卷中心 Servlet：列出待阅卷答卷，查看考生作答并为简答题打分，提交后结算总分。
 */
@WebServlet(urlPatterns = {"/admin/grades", "/admin/grade/detail", "/admin/grade/submit"})
public class AdminGradeServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();
    private final ExamService examService = new ExamServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if ("/admin/grade/detail".equals(path)) {
            Integer id = WebUtil.parseInt(req.getParameter("id"), null);
            try {
                ExamRecord record = recordService.getOwnedRecord(id, null, true);
                Exam exam = examService.getById(record.getExamId());
                List<Question> questions = recordService.buildResultQuestions(record);
                List<ExamBehavior> behaviors = recordService.listBehaviors(id);
                req.setAttribute("record", record);
                req.setAttribute("exam", exam);
                req.setAttribute("questions", questions);
                req.setAttribute("behaviors", behaviors);
                req.setAttribute("readonly", record.getStatus() == null || record.getStatus() != 1);
                req.setAttribute("adminActive", "grades");
                req.setAttribute("pageTitle", "阅卷中心");
                req.getRequestDispatcher("/WEB-INF/views/admin/grade_detail.jsp").forward(req, resp);
            } catch (BusinessException e) {
                WebUtil.redirectWithMsg(req, resp, "/admin/grades", e.getMessage());
            }
            return;
        }
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<ExamRecord> page = recordService.findPage(null, 1, null, keyword, null, pageNum, 8);
        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("baseUrl", req.getContextPath() + "/admin/grades?keyword=" + WebUtil.urlEncode(keyword));
        req.setAttribute("adminActive", "grades");
        req.setAttribute("pageTitle", "阅卷中心");
        req.getRequestDispatcher("/WEB-INF/views/admin/grades.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        Map<Integer, BigDecimal> scores = new HashMap<>();
        Enumeration<String> names = req.getParameterNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (name.startsWith("score_")) {
                Integer qid = WebUtil.parseInt(name.substring("score_".length()), null);
                if (qid != null) {
                    BigDecimal sc = WebUtil.parseDecimal(req.getParameter(name));
                    scores.put(qid, sc == null ? BigDecimal.ZERO : sc);
                }
            }
        }
        try {
            recordService.grade(id, scores);
            WebUtil.redirectWithMsg(req, resp, "/admin/grades", "阅卷完成，成绩已发布并通知考生");
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, "/admin/grade/detail?id=" + id, e.getMessage());
        }
    }
}
