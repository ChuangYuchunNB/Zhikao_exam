package com.zhikao.dao;

import com.zhikao.entity.ExamQuestion;
import com.zhikao.entity.Question;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 试卷题目关联（组卷）数据访问接口。
 */
public interface ExamQuestionDao {

    /** 批量写入组卷结果，parameterType 为 List<ExamQuestion> */
    int batchInsert(@Param("list") List<ExamQuestion> list);

    int deleteByExam(Integer examId);

    /** 按试卷顺序查询题目（含本卷分值 score 与 examQuestionId） */
    List<Question> findQuestionsByExam(Integer examId);

    int countByQuestion(Integer questionId);

    List<Integer> findQuestionIdsByExam(Integer examId);
}
