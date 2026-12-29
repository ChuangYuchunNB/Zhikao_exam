package com.zhikao.util;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.Reader;

/**
 * MyBatis 工具类：应用启动时构建全局唯一的 SqlSessionFactory。
 */
public class MyBatisUtil {

    private static final SqlSessionFactory FACTORY;

    static {
        try (Reader reader = Resources.getResourceAsReader("mybatis-config.xml")) {
            FACTORY = new SqlSessionFactoryBuilder().build(reader);
        } catch (IOException e) {
            throw new RuntimeException("MyBatis 初始化失败，请检查 mybatis-config.xml", e);
        }
    }

    private MyBatisUtil() {
    }

    public static SqlSessionFactory getSqlSessionFactory() {
        return FACTORY;
    }

    /** 打开一个 SqlSession（调用方负责 close，建议 try-with-resources） */
    public static SqlSession openSession() {
        return FACTORY.openSession();
    }

    /** 打开一个手动提交的 SqlSession，用于需要事务控制的业务（如交卷判分） */
    public static SqlSession openSession(boolean autoCommit) {
        return FACTORY.openSession(autoCommit);
    }
}
