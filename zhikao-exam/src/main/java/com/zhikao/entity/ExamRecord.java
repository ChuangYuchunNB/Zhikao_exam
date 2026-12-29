package com.zhikao.entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 考试记录（答卷）实体：status 0进行中 1待阅卷 2已完成。
 * 附带成绩列表、监控中心展示所需的非表字段。
 */
public class ExamRecord {

    private Integer id;
    private Integer examId;
    private Integer userId;
    private Date startTime;
    private Date submitTime;
    private Integer status;
    private BigDecimal objectiveScore;
    private BigDecimal subjectiveScore;
    private BigDecimal totalScore;
    private Integer passed;
    private Integer switchCount;
    private Integer awaySeconds;
    private String riskLevel;
    private Integer abnormal;
    private Integer autoSubmitted;
    private String answersJson;
    private Date createTime;

    /** 非表字段 */
    private String examTitle;
    private String subjectName;
    private String userName;
    private String realName;
    private String studentNo;
    private BigDecimal passScore;
    private Date endTime;
    private Integer durationMin;
    private Integer switchLimit;
    private Integer behaviorCount;

    public String getStatusName() {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0: return "进行中";
            case 1: return "待阅卷";
            case 2: return "已完成";
            default: return "未知";
        }
    }

    public String getRiskLabel() {
        if ("HIGH".equals(riskLevel)) {
            return "高风险";
        }
        if ("WARN".equals(riskLevel)) {
            return "警告";
        }
        return "正常";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getExamId() { return examId; }
    public void setExamId(Integer examId) { this.examId = examId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }
    public Date getSubmitTime() { return submitTime; }
    public void setSubmitTime(Date submitTime) { this.submitTime = submitTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public BigDecimal getObjectiveScore() { return objectiveScore; }
    public void setObjectiveScore(BigDecimal objectiveScore) { this.objectiveScore = objectiveScore; }
    public BigDecimal getSubjectiveScore() { return subjectiveScore; }
    public void setSubjectiveScore(BigDecimal subjectiveScore) { this.subjectiveScore = subjectiveScore; }
    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }
    public Integer getPassed() { return passed; }
    public void setPassed(Integer passed) { this.passed = passed; }
    public Integer getSwitchCount() { return switchCount; }
    public void setSwitchCount(Integer switchCount) { this.switchCount = switchCount; }
    public Integer getAwaySeconds() { return awaySeconds; }
    public void setAwaySeconds(Integer awaySeconds) { this.awaySeconds = awaySeconds; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public Integer getAbnormal() { return abnormal; }
    public void setAbnormal(Integer abnormal) { this.abnormal = abnormal; }
    public Integer getAutoSubmitted() { return autoSubmitted; }
    public void setAutoSubmitted(Integer autoSubmitted) { this.autoSubmitted = autoSubmitted; }
    public String getAnswersJson() { return answersJson; }
    public void setAnswersJson(String answersJson) { this.answersJson = answersJson; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public BigDecimal getPassScore() { return passScore; }
    public void setPassScore(BigDecimal passScore) { this.passScore = passScore; }
    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public Integer getSwitchLimit() { return switchLimit; }
    public void setSwitchLimit(Integer switchLimit) { this.switchLimit = switchLimit; }
    public Integer getBehaviorCount() { return behaviorCount; }
    public void setBehaviorCount(Integer behaviorCount) { this.behaviorCount = behaviorCount; }
}
