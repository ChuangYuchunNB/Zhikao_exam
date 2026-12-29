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
import java.util.List;

/**
 * 成绩管理 Servlet：按考试、状态、风险等级与关键字检索全部答卷，并查看答卷详情。
 */
@WebServlet(urlPatterns = {"/admin/records", "/admin/record/detail"})
public class AdminRecordServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();
    private final ExamService examService = new ExamServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if ("/admin/record/detail".equals(path)) {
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
                req.setAttribute("readonly", true);
                req.setAttribute("adminActive", "records");
                req.setAttribute("pageTitle", "答卷详情");
                req.getRequestDispatcher("/WEB-INF/views/admin/grade_detail.jsp").forward(req, resp);
            } catch (BusinessException e) {
                WebUtil.redirectWithMsg(req, resp, "/admin/records", e.getMessage());
            }
            return;
        }
        Integer examId = WebUtil.parseInt(req.getParameter("examId"), null);
        Integer status = WebUtil.parseInt(req.getParameter("status"), null);
        String riskLevel = WebUtil.trim(req.getParameter("riskLevel"));
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<ExamRecord> page = recordService.findPage(examId, status, riskLevel, keyword, null, pageNum, 8);
        List<Exam> exams = examService.findPage(null, null, null, 1, 100).getList();
        req.setAttribute("page", page);
        req.setAttribute("exams", exams);
        req.setAttribute("examId", examId);
        req.setAttribute("status", status);
        req.setAttribute("riskLevel", riskLevel);
        req.setAttribute("keyword", keyword);
        StringBuilder baseUrl = new StringBuilder(req.getContextPath()).append("/admin/records?keyword=").append(WebUtil.urlEncode(keyword));
        if (examId != null) {
            baseUrl.append("&examId=").append(examId);
        }
        if (status != null) {
            baseUrl.append("&status=").append(status);
        }
        if (!riskLevel.isEmpty()) {
            baseUrl.append("&riskLevel=").append(WebUtil.urlEncode(riskLevel));
        }
        req.setAttribute("baseUrl", baseUrl.toString());
        req.setAttribute("adminActive", "records");
        req.setAttribute("pageTitle", "成绩管理");
        req.getRequestDispatcher("/WEB-INF/views/admin/records.jsp").forward(req, resp);
    }
}
