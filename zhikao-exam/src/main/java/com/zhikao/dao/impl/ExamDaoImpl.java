package com.zhikao.dao.impl;

import com.zhikao.dao.ExamDao;
import com.zhikao.entity.Exam;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考试 DAO 实现。
 */
public class ExamDaoImpl implements ExamDao {

    private static final String NS = "com.zhikao.dao.ExamDao";

    @Override
    public Exam findById(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findById", id);
        }
    }

    @Override
    public int insert(Exam exam) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", exam);
            session.commit();
            return rows;
        }
    }

    @Override
    public int update(Exam exam) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".update", exam);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateStatus(Integer id, Integer status) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("status", status);
            int rows = session.update(NS + ".updateStatus", params);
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
    public List<Exam> findPage(String keyword, Integer subjectId, Integer status, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("subjectId", subjectId);
            params.put("status", status);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPage", params);
        }
    }

    @Override
    public int count(String keyword, Integer subjectId, Integer status) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("subjectId", subjectId);
            params.put("status", status);
            Integer count = session.selectOne(NS + ".count", params);
            return count == null ? 0 : count;
        }
    }

    @Override
    public List<Exam> findHall(String keyword, Integer subjectId, String state, Integer userId, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("subjectId", subjectId);
            params.put("state", state);
            params.put("userId", userId);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findHall", params);
        }
    }

    @Override
    public int countHall(String keyword, Integer subjectId, String state, Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("subjectId", subjectId);
            params.put("state", state);
            params.put("userId", userId);
            Integer count = session.selectOne(NS + ".countHall", params);
            return count == null ? 0 : count;
        }
    }

    @Override
    public List<Exam> findOngoing(Integer userId, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("limit", limit);
            return session.selectList(NS + ".findOngoing", params);
        }
    }

    @Override
    public int countAll() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countAll");
            return count == null ? 0 : count;
        }
    }

    @Override
    public int countBySubject(Integer subjectId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countBySubject", subjectId);
            return count == null ? 0 : count;
        }
    }
}
