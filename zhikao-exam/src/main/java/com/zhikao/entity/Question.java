package com.zhikao.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zhikao.util.JsonUtil;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 题目实体：type 1单选 2多选 3判断 4填空 5简答；选项以 JSON 数组字符串存储。
 * 同时作为试卷题目视图对象使用：examQuestionId / score / sortOrder 在组卷查询时填充。
 */
public class Question {

    private Integer id;
    private Integer subjectId;
    private Integer type;
    private Integer difficulty;
    private String content;
    private String options;
    private String answer;
    private String analysis;
    private BigDecimal score;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    /** 非表字段：试卷题目关联信息与科目名称 */
    private Integer examQuestionId;
    private Integer sortOrder;
    private String subjectName;
    private String subjectIcon;
    /** 非表字段：考生作答内容与判分结果（答题页、成绩解析页使用） */
    private String studentAnswer;
    private Boolean correct;
    /** 非表字段：组卷编辑页标记该题是否已被选入当前试卷 */
    private Boolean selected;

    /** 将 options 的 JSON 字符串解析为选项列表，供 JSP 遍历渲染 */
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
    public Integer getSubjectId() { return subjectId; }
    public void setSubjectId(Integer subjectId) { this.subjectId = subjectId; }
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
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public Integer getExamQuestionId() { return examQuestionId; }
    public void setExamQuestionId(Integer examQuestionId) { this.examQuestionId = examQuestionId; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public String getSubjectIcon() { return subjectIcon; }
    public void setSubjectIcon(String subjectIcon) { this.subjectIcon = subjectIcon; }
    public String getStudentAnswer() { return studentAnswer; }
    public void setStudentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; }
    public Boolean getCorrect() { return correct; }
    public void setCorrect(Boolean correct) { this.correct = correct; }
    public Boolean getSelected() { return selected; }
    public void setSelected(Boolean selected) { this.selected = selected; }
}
