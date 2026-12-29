package com.zhikao.servlet;

import com.zhikao.entity.Exam;
import com.zhikao.entity.ExamRecord;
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

/**
 * 考试详情（考前须知）Servlet：展示考试信息、考场规则与考生当前的作答状态。
 */
@WebServlet("/exam/detail")
public class ExamDetailServlet extends HttpServlet {

    private final ExamService examService = new ExamServiceImpl();
    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        Exam exam = id == null ? null : examService.getById(id);
        if (exam == null || exam.getStatus() == null || exam.getStatus() == 0) {
            resp.sendError(404);
            return;
        }
        User loginUser = WebUtil.getLoginUser(req);
        ExamRecord record = loginUser == null ? null : recordService.getRecordByExam(id, loginUser.getId());
        if (record != null && record.getStatus() != null && record.getStatus() == 0) {
            // 若进行中的答卷已超时，进入详情页时即完成自动收卷
            if (recordService.remainingSeconds(record) <= 0) {
                recordService.submitExam(record.getId(), loginUser.getId(), null, true);
                record = recordService.getRecord(record.getId());
            }
        }
        req.setAttribute("exam", exam);
        req.setAttribute("record", record);
        req.setAttribute("active", "hall");
        req.setAttribute("pageTitle", exam.getTitle());
        req.getRequestDispatcher("/WEB-INF/views/exam/detail.jsp").forward(req, resp);
    }
}
