package com.zhikao.servlet;

import com.zhikao.service.StatsService;
import com.zhikao.service.impl.StatsServiceImpl;
import com.zhikao.util.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 数据看板 JSON 接口：为 admin.js 的 Canvas 图表提供科目题量、近 7 天趋势、风险分布与成绩分布数据。
 */
@WebServlet("/admin/stats")
public class AdminStatsServlet extends HttpServlet {

    private final StatsService statsService = new StatsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("overview", statsService.overview());
        data.put("subjectStats", statsService.subjectQuestionStats());
        data.put("trend", statsService.trend7());
        data.put("riskStats", statsService.riskDistribution());
        data.put("scoreStats", statsService.scoreDistribution());
        JsonUtil.write(resp, JsonUtil.ok("ok", data));
    }
}
