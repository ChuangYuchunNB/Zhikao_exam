package com.zhikao.dao;

import com.zhikao.entity.Exam;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 考试数据访问接口。
 */
public interface ExamDao {

    Exam findById(Integer id);

    int insert(Exam exam);

    int update(Exam exam);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int delete(Integer id);

    /** 后台考试列表（含科目名、题目数、参考人数） */
    List<Exam> findPage(@Param("keyword") String keyword, @Param("subjectId") Integer subjectId,
                        @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    int count(@Param("keyword") String keyword, @Param("subjectId") Integer subjectId, @Param("status") Integer status);

    /** 考试大厅列表：state 取值 ongoing / upcoming / ended，为空表示全部 */
    List<Exam> findHall(@Param("keyword") String keyword, @Param("subjectId") Integer subjectId,
                        @Param("state") String state, @Param("userId") Integer userId,
                        @Param("offset") int offset, @Param("limit") int limit);

    int countHall(@Param("keyword") String keyword, @Param("subjectId") Integer subjectId,
                  @Param("state") String state, @Param("userId") Integer userId);

    /** 首页展示正在进行中的考试 */
    List<Exam> findOngoing(@Param("userId") Integer userId, @Param("limit") int limit);

    int countAll();

    int countBySubject(Integer subjectId);
}
