package com.zhikao.dao.impl;

import com.zhikao.dao.SubjectDao;
import com.zhikao.entity.Subject;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考试科目 DAO 实现。
 */
public class SubjectDaoImpl implements SubjectDao {

    private static final String NS = "com.zhikao.dao.SubjectDao";

    @Override
    public List<Subject> findAll() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findAll");
        }
    }

    @Override
    public List<Subject> findActive() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findActive");
        }
    }

    @Override
    public Subject findById(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findById", id);
        }
    }

    @Override
    public int insert(Subject subject) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", subject);
            session.commit();
            return rows;
        }
    }

    @Override
    public int update(Subject subject) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".update", subject);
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
}
