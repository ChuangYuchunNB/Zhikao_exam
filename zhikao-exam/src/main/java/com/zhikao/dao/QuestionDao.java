package com.zhikao.dao;

import com.zhikao.entity.Question;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 题库数据访问接口。
 */
public interface QuestionDao {

    Question findById(Integer id);

    int insert(Question question);

    int update(Question question);

    int delete(Integer id);

    List<Question> findPage(@Param("subjectId") Integer subjectId, @Param("type") Integer type,
                            @Param("difficulty") Integer difficulty, @Param("keyword") String keyword,
                            @Param("offset") int offset, @Param("limit") int limit);

    int count(@Param("subjectId") Integer subjectId, @Param("type") Integer type,
              @Param("difficulty") Integer difficulty, @Param("keyword") String keyword);

    /** 查询可用于组卷的启用题目（最多返回 300 条） */
    List<Question> findForPaper(@Param("subjectId") Integer subjectId, @Param("type") Integer type,
                                @Param("difficulty") Integer difficulty, @Param("keyword") String keyword);

    int countAll();

    int countBySubject(Integer subjectId);
}
