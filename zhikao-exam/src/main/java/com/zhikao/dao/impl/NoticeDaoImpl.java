package com.zhikao.dao.impl;

import com.zhikao.dao.NoticeDao;
import com.zhikao.entity.Notice;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公告 DAO 实现。
 */
public class NoticeDaoImpl implements NoticeDao {

    private static final String NS = "com.zhikao.dao.NoticeDao";

    @Override
    public List<Notice> findPage(String keyword, String category, Integer status, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("category", category);
            params.put("status", status);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPage", params);
        }
    }

    @Override
    public int count(String keyword, String category, Integer status) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("category", category);
            params.put("status", status);
            Integer count = session.selectOne(NS + ".count", params);
            return count == null ? 0 : count;
        }
    }

    @Override
    public Notice findById(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findById", id);
        }
    }

    @Override
    public int insert(Notice notice) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", notice);
            session.commit();
            return rows;
        }
    }

    @Override
    public int update(Notice notice) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".update", notice);
            session.commit();
            return rows;
        }
    }

    @Override
    public int delete(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.delete(NS + ".delete", id);
            session.commit();
            return rows;
        }
    }

    @Override
    public int incrementViews(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".incrementViews", id);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<Notice> findLatest(int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findLatest", limit);
        }
    }
}
