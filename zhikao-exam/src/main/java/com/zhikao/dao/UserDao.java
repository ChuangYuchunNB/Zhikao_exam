package com.zhikao.dao;

import com.zhikao.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户数据访问接口。
 */
public interface UserDao {

    User findById(Integer id);

    User findByUsername(String username);

    int insert(User user);

    /** 学生修改个人资料（姓名、学院、专业、手机、邮箱） */
    int updateProfile(User user);

    /** 管理员编辑用户（姓名、学号、学院、专业、角色、状态） */
    int updateByAdmin(User user);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int updatePassword(@Param("id") Integer id, @Param("password") String password, @Param("salt") String salt);

    int updateLoginTime(Integer id);

    List<User> findPage(@Param("keyword") String keyword, @Param("role") String role,
                        @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    int count(@Param("keyword") String keyword, @Param("role") String role, @Param("status") Integer status);

    List<Integer> findStudentIds();

    int countStudents();
}
