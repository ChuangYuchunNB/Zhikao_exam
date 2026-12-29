package com.zhikao.dao.impl;

import com.zhikao.dao.ExamQuestionDao;
import com.zhikao.entity.ExamQuestion;
import com.zhikao.entity.Question;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 试卷题目关联（组卷）DAO 实现。
 */
public class ExamQuestionDaoImpl implements ExamQuestionDao {

    private static final String NS = "com.zhikao.dao.ExamQuestionDao";

    @Override
    public int batchInsert(List<ExamQuestion> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("list", list);
            int rows = session.insert(NS + ".batchInsert", params);
            session.commit();
            return rows;
        }
    }

    @Override
    public int deleteByExam(Integer examId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.delete(NS + ".deleteByExam", examId);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<Question> findQuestionsByExam(Integer examId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findQuestionsByExam", examId);
        }
    }

    @Override
    public int countByQuestion(Integer questionId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countByQuestion", questionId);
            return count == null ? 0 : count;
        }
    }

    @Override
    public List<Integer> findQuestionIdsByExam(Integer examId) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findQuestionIdsByExam", examId);
        }
    }
}
