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
import java.net.URLEncoder;

/**
 * 开始考试 Servlet：校验考试时间窗口与重复作答后创建答卷并跳转到答题页。
 */
@WebServlet("/exam/start")
public class ExamStartServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/exam/hall");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer examId = WebUtil.parseInt(req.getParameter("examId"), null);
        if (examId == null) {
            resp.sendRedirect(req.getContextPath() + "/exam/hall");
            return;
        }
        try {
            ExamRecord record = recordService.startExam(examId, loginUser.getId());
            resp.sendRedirect(req.getContextPath() + "/exam/paper?id=" + record.getId());
        } catch (BusinessException e) {
            String msg = URLEncoder.encode(e.getMessage(), "UTF-8");
            resp.sendRedirect(req.getContextPath() + "/exam/detail?id=" + examId + "&msg=" + msg);
        }
    }
}
