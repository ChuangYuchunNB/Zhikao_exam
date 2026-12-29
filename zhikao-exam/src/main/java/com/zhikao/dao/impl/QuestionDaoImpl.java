package com.zhikao.dao.impl;

import com.zhikao.dao.QuestionDao;
import com.zhikao.entity.Question;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库 DAO 实现。
 */
public class QuestionDaoImpl implements QuestionDao {

    private static final String NS = "com.zhikao.dao.QuestionDao";

    @Override
    public Question findById(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findById", id);
        }
    }

    @Override
    public int insert(Question question) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", question);
            session.commit();
            return rows;
        }
    }

    @Override
    public int update(Question question) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".update", question);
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
    public List<Question> findPage(Integer subjectId, Integer type, Integer difficulty, String keyword, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("subjectId", subjectId);
            params.put("type", type);
            params.put("difficulty", difficulty);
            params.put("keyword", keyword);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPage", params);
        }
    }

    @Override
    public int count(Integer subjectId, Integer type, Integer difficulty, String keyword) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("subjectId", subjectId);
            params.put("type", type);
            params.put("difficulty", difficulty);
            params.put("keyword", keyword);
            Integer count = session.selectOne(NS + ".count", params);
            return count == null ? 0 : count;
        }
    }

    @Override
    public List<Question> findForPaper(Integer subjectId, Integer type, Integer difficulty, String keyword) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("subjectId", subjectId);
            params.put("type", type);
            params.put("difficulty", difficulty);
            params.put("keyword", keyword);
            return session.selectList(NS + ".findForPaper", params);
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
