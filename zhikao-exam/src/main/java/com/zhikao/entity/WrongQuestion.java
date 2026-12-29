package com.zhikao.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zhikao.util.JsonUtil;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 错题本实体：记录学生答错的题目，联表查询时填充题目内容用于复习。
 */
public class WrongQuestion {

    private Integer id;
    private Integer userId;
    private Integer questionId;
    private Integer examId;
    private Integer wrongTimes;
    private Date lastTime;

    /** 非表字段：联表查询得到的题目信息 */
    private Integer type;
    private Integer difficulty;
    private String content;
    private String options;
    private String answer;
    private String analysis;
    private String subjectName;
    private Integer subjectId;
    private String examTitle;

    public List<String> getOptionList() {
        if (options == null || options.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return JsonUtil.mapper().readValue(options, new TypeReference<List<String>>() { });
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public String getTypeName() {
        if (type == null) {
            return "";
        }
        switch (type) {
            case 1: return "单选题";
            case 2: return "多选题";
            case 3: return "判断题";
            case 4: return "填空题";
            case 5: return "简答题";
            default: return "未知题型";
        }
    }

    public String getDifficultyName() {
        if (difficulty == null) {
            return "";
        }
        return difficulty == 1 ? "简单" : (difficulty == 2 ? "中等" : "困难");
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getQuestionId() { return questionId; }
    public void setQuestionId(Integer questionId) { this.questionId = questionId; }
    public Integer getExamId() { return examId; }
    public void setExamId(Integer examId) { this.examId = examId; }
    public Integer getWrongTimes() { return wrongTimes; }
    public void setWrongTimes(Integer wrongTimes) { this.wrongTimes = wrongTimes; }
    public Date getLastTime() { return lastTime; }
    public void setLastTime(Date lastTime) { this.lastTime = lastTime; }
    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }
    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public Integer getSubjectId() { return subjectId; }
    public void setSubjectId(Integer subjectId) { this.subjectId = subjectId; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
}
