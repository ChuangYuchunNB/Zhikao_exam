package com.zhikao.entity;

import java.util.Date;

/**
 * 公告实体：category 取值 考试安排 / 系统公告 / 政策通知。
 */
public class Notice {

    private Integer id;
    private String title;
    private String category;
    private String content;
    private Integer top;
    private Integer views;
    private Integer status;
    private Integer createBy;
    private Date createTime;
    private Date updateTime;

    /** 非表字段：发布人姓名 */
    private String authorName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getTop() { return top; }
    public void setTop(Integer top) { this.top = top; }
    public Integer getViews() { return views; }
    public void setViews(Integer views) { this.views = views; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getCreateBy() { return createBy; }
    public void setCreateBy(Integer createBy) { this.createBy = createBy; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
}
