package com.zhikao.servlet;

import com.zhikao.entity.ExamBehavior;
import com.zhikao.entity.ExamRecord;
import com.zhikao.service.RecordService;
import com.zhikao.service.StatsService;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.service.impl.StatsServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 考务监控（异常行为中心）Servlet：展示正在作答的考生、风险答卷与异常行为日志流水。
 */
@WebServlet("/admin/monitor")
public class AdminMonitorServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();
    private final StatsService statsService = new StatsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        recordService.syncExpired();
        String risk = WebUtil.trim(req.getParameter("risk"));
        String keyword = WebUtil.trim(req.getParameter("keyword"));
        List<ExamBehavior> behaviors = recordService.recentBehaviors(risk, keyword, 60);
        List<ExamRecord> inProgress = recordService.findInProgress();
        List<ExamRecord> highRecords = recordService.findPage(null, null, "HIGH", keyword, null, 1, 8).getList();
        List<ExamRecord> warnRecords = recordService.findPage(null, null, "WARN", keyword, null, 1, 8).getList();
        Map<String, Object> overview = statsService.overview();
        req.setAttribute("behaviors", behaviors);
        req.setAttribute("inProgress", inProgress);
        req.setAttribute("highRecords", highRecords);
        req.setAttribute("warnRecords", warnRecords);
        req.setAttribute("overview", overview);
        req.setAttribute("riskStats", statsService.riskDistribution());
        req.setAttribute("risk", risk);
        req.setAttribute("keyword", keyword);
        req.setAttribute("adminActive", "monitor");
        req.setAttribute("pageTitle", "考务监控");
        req.getRequestDispatcher("/WEB-INF/views/admin/monitor.jsp").forward(req, resp);
    }
}
