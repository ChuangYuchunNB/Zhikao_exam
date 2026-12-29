package com.zhikao.entity;

import java.math.BigDecimal;

/**
 * 试卷题目关联实体（组卷结果）。
 */
public class ExamQuestion {

    private Integer id;
    private Integer examId;
    private Integer questionId;
    private BigDecimal score;
    private Integer sortOrder;

    public ExamQuestion() {
    }

    public ExamQuestion(Integer examId, Integer questionId, BigDecimal score, Integer sortOrder) {
        this.examId = examId;
        this.questionId = questionId;
        this.score = score;
        this.sortOrder = sortOrder;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getExamId() { return examId; }
    public void setExamId(Integer examId) { this.examId = examId; }
    public Integer getQuestionId() { return questionId; }
    public void setQuestionId(Integer questionId) { this.questionId = questionId; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
