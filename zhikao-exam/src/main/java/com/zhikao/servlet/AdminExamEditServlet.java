package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.Exam;
import com.zhikao.entity.Question;
import com.zhikao.entity.User;
import com.zhikao.service.ExamService;
import com.zhikao.service.QuestionService;
import com.zhikao.service.SubjectService;
import com.zhikao.service.impl.ExamServiceImpl;
import com.zhikao.service.impl.QuestionServiceImpl;
import com.zhikao.service.impl.SubjectServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考试编辑与组卷 Servlet：新建/编辑考试基本信息，从题库勾选题目组成试卷并设置每题分值。
 */
@WebServlet("/admin/exam/edit")
public class AdminExamEditServlet extends HttpServlet {

    private final ExamService examService = new ExamServiceImpl();
    private final QuestionService questionService = new QuestionServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        Integer qSubjectId = WebUtil.parseInt(req.getParameter("qSubjectId"), null);
        Integer qType = WebUtil.parseInt(req.getParameter("qType"), null);
        String qKeyword = WebUtil.trim(req.getParameter("qKeyword"));
        Exam exam = null;
        if (id != null) {
            exam = examService.getById(id);
            if (exam == null) {
                resp.sendError(404);
                return;
            }
            if (exam.getStatus() == null || exam.getStatus() != 0) {
                WebUtil.redirectWithMsg(req, resp, "/admin/exams", "只有草稿状态的考试可以编辑试卷");
                return;
            }
            if (qSubjectId == null && req.getParameter("qSubjectId") == null && exam.getSubjectId() != null) {
                qSubjectId = exam.getSubjectId();
            }
        }
        render(req, resp, exam, qSubjectId, qType, qKeyword, null, null, true);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        Exam form = new Exam();
        form.setId(id);
        form.setTitle(req.getParameter("title"));
        form.setSubjectId(WebUtil.parseInt(req.getParameter("subjectId"), null));
        form.setDescription(req.getParameter("description"));
        form.setDurationMin(WebUtil.parseInt(req.getParameter("durationMin"), null));
        form.setPassScore(WebUtil.parseDecimal(req.getParameter("passScore")));
        form.setSwitchLimit(WebUtil.parseInt(req.getParameter("switchLimit"), null));
        form.setShowAnswer(WebUtil.parseInt(req.getParameter("showAnswer"), 1));
        form.setCreateBy(loginUser.getId());

        List<Integer> questionIds = new ArrayList<>();
        Map<Integer, BigDecimal> scores = new HashMap<>();
        String[] qids = req.getParameterValues("questionId");
        if (qids != null) {
            for (String s : qids) {
                Integer qid = WebUtil.parseInt(s, null);
                if (qid != null) {
                    questionIds.add(qid);
                    scores.put(qid, WebUtil.parseDecimal(req.getParameter("score_" + qid)));
                }
            }
        }
        try {
            form.setStartTime(parseDate(req.getParameter("startTime"), "开考时间"));
            form.setEndTime(parseDate(req.getParameter("endTime"), "结束时间"));
            examService.save(form, questionIds, scores);
            WebUtil.redirectWithMsg(req, resp, "/admin/exams",
                    id == null ? "考试已保存为草稿（共组卷 " + questionIds.size() + " 题）" : "考试修改已保存");
        } catch (BusinessException e) {
            req.setAttribute("msg", e.getMessage());
            form.setStartTime(parseDateQuiet(req.getParameter("startTime")));
            form.setEndTime(parseDateQuiet(req.getParameter("endTime")));
            form.setStatus(0);
            form.setTotalScore(BigDecimal.ZERO);
            render(req, resp, form, WebUtil.parseInt(req.getParameter("qSubjectId"), null),
                    WebUtil.parseInt(req.getParameter("qType"), null), WebUtil.trim(req.getParameter("qKeyword")),
                    questionIds, scores, false);
        }
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, Exam exam, Integer qSubjectId,
                        Integer qType, String qKeyword, List<Integer> submittedIds,
                        Map<Integer, BigDecimal> submittedScores, boolean useDbSelection)
            throws ServletException, IOException {
        List<Question> questions = questionService.findForPaper(qSubjectId, qType, null, qKeyword);
        if (useDbSelection && exam != null && exam.getId() != null) {
            for (Question eq : examService.getQuestions(exam.getId())) {
                for (Question candidate : questions) {
                    if (candidate.getId().equals(eq.getId())) {
                        candidate.setSelected(true);
                        candidate.setScore(eq.getScore());
                        candidate.setSortOrder(eq.getSortOrder());
                    }
                }
            }
        }
        if (submittedIds != null) {
            for (Question candidate : questions) {
                if (submittedIds.contains(candidate.getId())) {
                    candidate.setSelected(true);
                    BigDecimal sc = submittedScores == null ? null : submittedScores.get(candidate.getId());
                    if (sc != null) {
                        candidate.setScore(sc);
                    }
                }
            }
        }
        req.setAttribute("exam", exam);
        req.setAttribute("questions", questions);
        req.setAttribute("subjects", subjectService.listAll());
        req.setAttribute("qSubjectId", qSubjectId);
        req.setAttribute("qType", qType);
        req.setAttribute("qKeyword", qKeyword);
        req.setAttribute("adminActive", "exams");
        req.setAttribute("pageTitle", exam == null || exam.getId() == null ? "新建考试与组卷" : "编辑考试与组卷");
        req.getRequestDispatcher("/WEB-INF/views/admin/exam_edit.jsp").forward(req, resp);
    }

    private Date parseDate(String value, String label) {
        if (WebUtil.isBlank(value)) {
            throw new BusinessException("请填写" + label);
        }
        String v = value.trim().replace('T', ' ');
        if (v.length() == 16) {
            v = v + ":00";
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(v);
        } catch (ParseException e) {
            throw new BusinessException(label + "格式不正确");
        }
    }

    private Date parseDateQuiet(String value) {
        try {
            return parseDate(value, "时间");
        } catch (Exception e) {
            return null;
        }
    }
}
