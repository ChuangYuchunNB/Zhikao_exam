package com.zhikao.servlet;

import com.zhikao.common.BusinessException;
import com.zhikao.entity.User;
import com.zhikao.service.RecordService;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.util.JsonUtil;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * 异常行为上报接口（AJAX）：记录切屏、窗口失焦、复制、粘贴、右键等行为，
 * 服务端实时计算风险等级，切屏超限时返回 autoSubmitted=true 并已完成强制交卷。
 */
@WebServlet("/exam/behavior")
public class ExamBehaviorServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        String type = req.getParameter("type");
        String detail = req.getParameter("detail");
        int awaySeconds = WebUtil.parseInt(req.getParameter("awaySeconds"), 0);
        try {
            Map<String, Object> data = recordService.reportBehavior(id, loginUser.getId(), type, detail, awaySeconds);
            Object msg = data.get("msg");
            JsonUtil.write(resp, JsonUtil.ok(msg == null ? "已记录" : String.valueOf(msg), data));
        } catch (BusinessException e) {
            JsonUtil.write(resp, JsonUtil.fail(400, e.getMessage()));
        }
    }
}
