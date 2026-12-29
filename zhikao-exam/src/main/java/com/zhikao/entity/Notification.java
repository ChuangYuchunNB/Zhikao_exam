package com.zhikao.entity;

import java.util.Date;

/**
 * 站内消息实体：type 取值 EXAM 考试提醒 / GRADE 成绩通知 / SYSTEM 系统消息。
 */
public class Notification {

    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String type;
    private String link;
    private Integer isRead;
    private Date createTime;

    public String getTypeName() {
        if ("EXAM".equals(type)) {
            return "考试提醒";
        }
        if ("GRADE".equals(type)) {
            return "成绩通知";
        }
        return "系统消息";
    }

    public String getTypeIcon() {
        if ("EXAM".equals(type)) {
            return "📝";
        }
        if ("GRADE".equals(type)) {
            return "🏆";
        }
        return "📢";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
