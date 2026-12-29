package com.zhikao.dao.impl;

import com.zhikao.dao.WrongQuestionDao;
import com.zhikao.entity.WrongQuestion;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 错题本 DAO 实现。
 */
public class WrongQuestionDaoImpl implements WrongQuestionDao {

    private static final String NS = "com.zhikao.dao.WrongQuestionDao";

    @Override
    public int upsert(Integer userId, Integer questionId, Integer examId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("questionId", questionId);
            params.put("examId", examId);
            int rows = session.insert(NS + ".upsert", params);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<WrongQuestion> findPage(Integer userId, Integer subjectId, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("subjectId", subjectId);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPage", params);
        }
    }

    @Override
    public int count(Integer userId, Integer subjectId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("subjectId", subjectId);
            Integer count = session.selectOne(NS + ".count", params);
            return count == null ? 0 : count;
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

    @Override
    public int countByUser(Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countByUser", userId);
            return count == null ? 0 : count;
        }
    }
}
