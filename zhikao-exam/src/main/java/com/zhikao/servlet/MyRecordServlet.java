package com.zhikao.servlet;

import com.zhikao.common.PageResult;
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
 * 我的考试记录 Servlet。
 */
@WebServlet("/my/records")
public class MyRecordServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        int pageNum = WebUtil.parseInt(req.getParameter("page"), 1);
        PageResult<ExamRecord> page = recordService.findMyRecords(loginUser.getId(), pageNum);
        req.setAttribute("page", page);
        req.setAttribute("baseUrl", req.getContextPath() + "/my/records");
        req.setAttribute("userActive", "records");
        req.setAttribute("pageTitle", "我的考试");
        req.getRequestDispatcher("/WEB-INF/views/user/records.jsp").forward(req, resp);
    }
}
