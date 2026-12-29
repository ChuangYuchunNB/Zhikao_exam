package com.zhikao.servlet;

import com.zhikao.common.PageResult;
import com.zhikao.entity.ExamRecord;
import com.zhikao.service.RecordService;
import com.zhikao.service.StatsService;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.service.impl.StatsServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 后台数据看板 Servlet：输出总览指标、待阅卷答卷与最近提交记录，图表数据由 /admin/stats 提供。
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final StatsService statsService = new StatsServiceImpl();
    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 进入看板时顺带将已超时的进行中答卷自动收卷
        recordService.syncExpired();
        PageResult<ExamRecord> recent = recordService.findPage(null, null, null, null, null, 1, 5);
        PageResult<ExamRecord> pending = recordService.findPage(null, 1, null, null, null, 1, 4);
        req.setAttribute("overview", statsService.overview());
        req.setAttribute("recentRecords", recent.getList());
        req.setAttribute("pendingRecords", pending.getList());
        req.setAttribute("adminActive", "dashboard");
        req.setAttribute("pageTitle", "数据看板");
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
