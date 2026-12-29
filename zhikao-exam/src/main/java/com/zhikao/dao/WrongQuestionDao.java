package com.zhikao.dao;

import com.zhikao.entity.WrongQuestion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 错题本数据访问接口。
 */
public interface WrongQuestionDao {

    /** 新增错题；若已存在则答错次数 +1 并刷新最近答错时间 */
    int upsert(@Param("userId") Integer userId, @Param("questionId") Integer questionId,
               @Param("examId") Integer examId);

    List<WrongQuestion> findPage(@Param("userId") Integer userId, @Param("subjectId") Integer subjectId,
                                 @Param("offset") int offset, @Param("limit") int limit);

    int count(@Param("userId") Integer userId, @Param("subjectId") Integer subjectId);

    int delete(@Param("id") Integer id, @Param("userId") Integer userId);

    int countByUser(Integer userId);
}
