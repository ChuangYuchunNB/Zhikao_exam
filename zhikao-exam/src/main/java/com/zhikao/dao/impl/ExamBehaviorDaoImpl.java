package com.zhikao.dao.impl;

import com.zhikao.dao.ExamBehaviorDao;
import com.zhikao.entity.ExamBehavior;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 异常行为日志 DAO 实现。
 */
public class ExamBehaviorDaoImpl implements ExamBehaviorDao {

    private static final String NS = "com.zhikao.dao.ExamBehaviorDao";

    @Override
    public int insert(ExamBehavior behavior) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", behavior);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<ExamBehavior> findByRecordId(Integer recordId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findByRecordId", recordId);
        }
    }

    @Override
    public List<ExamBehavior> findRecent(String riskLevel, String keyword, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("riskLevel", riskLevel);
            params.put("keyword", keyword);
            params.put("limit", limit);
            return session.selectList(NS + ".findRecent", params);
        }
    }

    @Override
    public int countByRecord(Integer recordId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countByRecord", recordId);
            return count == null ? 0 : count;
        }
    }

    @Override
    public int countAll() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countAll");
            return count == null ? 0 : count;
        }
    }
}
