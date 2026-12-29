package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.ExamRecord;
import com.zhikao.entity.User;
import com.zhikao.service.RecordService;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 交卷 Servlet：提交作答数据，事务内完成客观题自动判分、错题收录与状态流转，随后跳转成绩页。
 */
@WebServlet("/exam/submit")
public class ExamSubmitServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        if (id == null) {
            resp.sendRedirect(req.getContextPath() + "/my/records");
            return;
        }
        String answers = req.getParameter("answers");
        boolean auto = "1".equals(req.getParameter("auto"));
        try {
            ExamRecord record = recordService.submitExam(id, loginUser.getId(), answers, auto);
            resp.sendRedirect(req.getContextPath() + "/exam/result?id=" + record.getId());
        } catch (BusinessException e) {
            WebUtil.redirectWithMsg(req, resp, "/my/records", e.getMessage());
        }
    }
}
