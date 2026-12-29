package com.zhikao.dao.impl;

import com.zhikao.dao.UserDao;
import com.zhikao.entity.User;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户 DAO 实现：每个方法独立打开/关闭 SqlSession，写操作提交事务。
 */
public class UserDaoImpl implements UserDao {

    private static final String NS = "com.zhikao.dao.UserDao";

    @Override
    public User findById(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findById", id);
        }
    }

    @Override
    public User findByUsername(String username) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectOne(NS + ".findByUsername", username);
        }
    }

    @Override
    public int insert(User user) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.insert(NS + ".insert", user);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateProfile(User user) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".updateProfile", user);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateByAdmin(User user) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".updateByAdmin", user);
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
    public int updatePassword(Integer id, String password, String salt) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("password", password);
            params.put("salt", salt);
            int rows = session.update(NS + ".updatePassword", params);
            session.commit();
            return rows;
        }
    }

    @Override
    public int updateLoginTime(Integer id) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            int rows = session.update(NS + ".updateLoginTime", id);
            session.commit();
            return rows;
        }
    }

    @Override
    public List<User> findPage(String keyword, String role, Integer status, int offset, int limit) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("role", role);
            params.put("status", status);
            params.put("offset", offset);
            params.put("limit", limit);
            return session.selectList(NS + ".findPage", params);
        }
    }

    @Override
    public int count(String keyword, String role, Integer status) {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("role", role);
            params.put("status", status);
            Integer count = session.selectOne(NS + ".count", params);
            return count == null ? 0 : count;
        }
    }

    @Override
    public List<Integer> findStudentIds() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".findStudentIds");
        }
    }

    @Override
    public int countStudents() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Integer count = session.selectOne(NS + ".countStudents");
            return count == null ? 0 : count;
        }
    }
}
