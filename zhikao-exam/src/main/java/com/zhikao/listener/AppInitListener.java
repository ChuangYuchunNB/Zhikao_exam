package com.zhikao.listener;

import com.zhikao.util.MyBatisUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * 应用初始化监听器：项目启动时预热 MyBatis 连接池并记录系统启动日志。
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // 触发静态代码块，提前构建 SqlSessionFactory，配置有误时启动阶段即可暴露
        MyBatisUtil.getSqlSessionFactory();
        sce.getServletContext().setAttribute("onlineCount", 0);
        sce.getServletContext().log("智考在线考试系统启动成功");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().log("智考在线考试系统已停止");
    }
}
