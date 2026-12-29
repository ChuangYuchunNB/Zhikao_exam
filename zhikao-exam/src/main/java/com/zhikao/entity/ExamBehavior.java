package com.zhikao.entity;

import java.util.Date;

/**
 * 异常行为日志实体：behaviorType 取值 SWITCH / BLUR / PASTE / COPY / CONTEXT。
 */
public class ExamBehavior {

    private Integer id;
    private Integer recordId;
    private String behaviorType;
    private String detail;
    private Date createTime;

    /** 非表字段：监控中心列表展示 */
    private String userName;
    private String realName;
    private String examTitle;
    private Integer examId;
    private String riskLevel;

    public String getTypeName() {
        if (behaviorType == null) {
            return "";
        }
        switch (behaviorType) {
            case "SWITCH": return "切屏";
            case "BLUR": return "窗口失焦";
            case "PASTE": return "粘贴内容";
            case "COPY": return "复制内容";
            case "CONTEXT": return "右键菜单";
            case "AUTO_SUBMIT": return "自动交卷";
            default: return behaviorType;
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }
    public String getBehaviorType() { return behaviorType; }
    public void setBehaviorType(String behaviorType) { this.behaviorType = behaviorType; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
    public Integer getExamId() { return examId; }
    public void setExamId(Integer examId) { this.examId = examId; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
}
