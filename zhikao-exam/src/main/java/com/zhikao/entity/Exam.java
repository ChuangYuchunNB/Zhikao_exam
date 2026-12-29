package com.zhikao.entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 考试实体：status 0草稿 1已发布 2已结束。
 * 附带考试大厅与列表页展示用的非表字段（科目名称、题目数、参考人数、我的记录状态等）。
 */
public class Exam {

    private Integer id;
    private String title;
    private Integer subjectId;
    private String description;
    private Date startTime;
    private Date endTime;
    private Integer durationMin;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private Integer switchLimit;
    private Integer showAnswer;
    private Integer status;
    private Integer createBy;
    private Date createTime;

    /** 非表字段 */
    private String subjectName;
    private String subjectIcon;
    private Integer questionCount;
    private Integer recordCount;
    private Integer myRecordId;
    private Integer myRecordStatus;
    private BigDecimal myTotalScore;
    /** 由 Service 根据当前时间计算的展示状态：draft / upcoming / ongoing / ended */
    private String state;

    public String getStatusName() {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0: return "草稿";
            case 1: return "已发布";
            case 2: return "已结束";
            default: return "未知";
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getSubjectId() { return subjectId; }
    public void setSubjectId(Integer subjectId) { this.subjectId = subjectId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }
    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }
    public BigDecimal getPassScore() { return passScore; }
    public void setPassScore(BigDecimal passScore) { this.passScore = passScore; }
    public Integer getSwitchLimit() { return switchLimit; }
    public void setSwitchLimit(Integer switchLimit) { this.switchLimit = switchLimit; }
    public Integer getShowAnswer() { return showAnswer; }
    public void setShowAnswer(Integer showAnswer) { this.showAnswer = showAnswer; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getCreateBy() { return createBy; }
    public void setCreateBy(Integer createBy) { this.createBy = createBy; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public String getSubjectIcon() { return subjectIcon; }
    public void setSubjectIcon(String subjectIcon) { this.subjectIcon = subjectIcon; }
    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }
    public Integer getRecordCount() { return recordCount; }
    public void setRecordCount(Integer recordCount) { this.recordCount = recordCount; }
    public Integer getMyRecordId() { return myRecordId; }
    public void setMyRecordId(Integer myRecordId) { this.myRecordId = myRecordId; }
    public Integer getMyRecordStatus() { return myRecordStatus; }
    public void setMyRecordStatus(Integer myRecordStatus) { this.myRecordStatus = myRecordStatus; }
    public BigDecimal getMyTotalScore() { return myTotalScore; }
    public void setMyTotalScore(BigDecimal myTotalScore) { this.myTotalScore = myTotalScore; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}
