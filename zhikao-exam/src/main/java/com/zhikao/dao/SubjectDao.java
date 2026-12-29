package com.zhikao.dao;

import com.zhikao.entity.Subject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 考试科目数据访问接口。
 */
public interface SubjectDao {

    /** 全部科目（含题目数量），按排序值升序 */
    List<Subject> findAll();

    /** 启用状态的科目，供组卷与筛选下拉框使用 */
    List<Subject> findActive();

    Subject findById(Integer id);

    int insert(Subject subject);

    int update(Subject subject);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int delete(Integer id);
}
