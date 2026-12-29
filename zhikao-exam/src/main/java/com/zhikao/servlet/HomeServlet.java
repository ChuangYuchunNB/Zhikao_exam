package com.zhikao.servlet;

import com.zhikao.entity.User;
import com.zhikao.service.ExamService;
import com.zhikao.service.NoticeService;
import com.zhikao.service.RecordService;
import com.zhikao.service.StatsService;
import com.zhikao.service.SubjectService;
import com.zhikao.service.impl.ExamServiceImpl;
import com.zhikao.service.impl.NoticeServiceImpl;
import com.zhikao.service.impl.RecordServiceImpl;
import com.zhikao.service.impl.StatsServiceImpl;
import com.zhikao.service.impl.SubjectServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 首页 Servlet：聚合进行中的考试、科目导航、最新公告、平台统计与个人最近记录。
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private final ExamService examService = new ExamServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();
    private final NoticeService noticeService = new NoticeServiceImpl();
    private final StatsService statsService = new StatsServiceImpl();
    private final RecordService recordService = new RecordServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User loginUser = WebUtil.getLoginUser(req);
        Integer userId = loginUser == null ? null : loginUser.getId();
        req.setAttribute("ongoingExams", examService.findOngoing(userId, 3));
        req.setAttribute("subjects", subjectService.listActive());
        req.setAttribute("notices", noticeService.latest(4));
        req.setAttribute("overview", statsService.overview());
        if (loginUser != null) {
            req.setAttribute("myRecords", recordService.findMyRecords(userId, 1).getList());
        }
        req.setAttribute("active", "home");
        req.setAttribute("pageTitle", "首页");
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
