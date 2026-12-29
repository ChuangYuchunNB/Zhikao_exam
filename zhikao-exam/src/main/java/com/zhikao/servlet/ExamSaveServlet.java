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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 自动保存作答进度接口（AJAX）：返回保存时间；若答卷已超时被自动交卷则返回 410 通知前端跳转。
 */
@WebServlet("/exam/save")
public class ExamSaveServlet extends HttpServlet {

    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer id = WebUtil.parseInt(req.getParameter("id"), null);
        String answers = req.getParameter("answers");
        try {
            recordService.saveAnswers(id, loginUser.getId(), answers);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("savedAt", new SimpleDateFormat("HH:mm:ss").format(new Date()));
            JsonUtil.write(resp, JsonUtil.ok("作答进度已保存", data));
        } catch (BusinessException e) {
            if (e.getMessage() != null && e.getMessage().contains("自动交卷")) {
                JsonUtil.write(resp, JsonUtil.result(410, e.getMessage(), id));
            } else {
                JsonUtil.write(resp, JsonUtil.fail(400, e.getMessage()));
            }
        }
    }
}
