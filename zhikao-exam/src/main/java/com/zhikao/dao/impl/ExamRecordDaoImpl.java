package com.zhikao.dao.impl;

import com.zhikao.dao.ExamRecordDao;
import com.zhikao.entity.ExamRecord;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考试记录（答卷）DAO 实现。
 */
public class ExamRecordDaoImpl implements ExamRecordDao {

    private static final String NS = "com.zhikao.dao.ExamRecordDao";

    @Override
    public ExamRecord findById(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findById", id);
        }
    }

    @Override
    public ExamRecord findByExamAndUser(Integer examId, Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("examId", examId);
            params.put("userId", userId);
            return session.selectOne(NS + ".findByExamAndUser", params);
        }
    }

    @Override
    public int insert(ExamRecord record) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", record);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateAnswers(Integer id, String answersJson) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("answersJson", answersJson);
            int rows = session.update(NS + ".updateAnswers", params);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateSubmit(ExamRecord record) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".updateSubmit", record);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateBehavior(Integer id, int switchCount, int awaySeconds, String riskLevel, int abnormal) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("switchCount", switchCount);
            params.put("awaySeconds", awaySeconds);
            params.put("riskLevel", riskLevel);
            params.put("abnormal", abnormal);
            int rows = session.update(NS + ".updateBehavior", params);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateGrade(ExamRecord record) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".updateGrade", record);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<ExamRecord> findPage(Integer examId, Integer status, String riskLevel, String keyword, Integer userId, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("examId", examId);
            params.put("status", status);
            params.put("riskLevel", riskLevel);
            params.put("keyword", keyword);
            params.put("userId", userId);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPage", params);
        }
    }

    @Override
    public int count(Integer examId, Integer status, String riskLevel, String keyword, Integer userId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("examId", examId);
            params.put("status", status);
            params.put("riskLevel", riskLevel);
            params.put("keyword", keyword);
            params.put("userId", userId);
            Integer count = session.selectOne(NS + ".count", params);
            return count == null ? 0 : count;
        }
    }

    @Override
    public List<ExamRecord> findInProgress() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findInProgress");
        }
    }

    @Override
    public List<ExamRecord> findRecentByUser(Integer userId, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("limit", limit);
            return session.selectList(NS + ".findRecentByUser", params);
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
    public int countByStatus(Integer status) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countByStatus", status);
            return count == null ? 0 : count;
        }
    }

    @Override
    public int countByExam(Integer examId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countByExam", examId);
            return count == null ? 0 : count;
        }
    }
}
