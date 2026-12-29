package com.zhikao.dao.impl;

import com.zhikao.dao.NotificationDao;
import com.zhikao.entity.Notification;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 站内消息 DAO 实现。
 */
public class NotificationDaoImpl implements NotificationDao {

    private static final String NS = "com.zhikao.dao.NotificationDao";

    @Override
    public int insert(Notification notification) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", notification);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<Notification> findPageByUser(Integer userId, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPageByUser", params);
        }
    }

    @Override
    public int countByUser(Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countByUser", userId);
            return count == null ? 0 : count;
        }
    }

    @Override
    public int countUnread(Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countUnread", userId);
            return count == null ? 0 : count;
        }
    }

    @Override
    public int markRead(Integer id, Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("userId", userId);
            int rows = session.update(NS + ".markRead", params);
            session.commit();
            return rows;
        }
    }

    @Override
    public int markAllRead(Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".markAllRead", userId);
            session.commit();
            return rows;
        }
    }

    @Override
    public int delete(Integer id, Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("userId", userId);
            int rows = session.delete(NS + ".delete", params);
            session.commit();
            return rows;
        }
    }
}
