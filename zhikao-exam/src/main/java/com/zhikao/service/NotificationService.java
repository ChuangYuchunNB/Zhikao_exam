package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.Notification;

/**
 * 站内消息业务接口。
 */
public interface NotificationService {

    void push(Integer userId, String title, String content, String type, String link);

    /** 向所有启用状态的学生群发消息（如新考试发布提醒） */
    void pushToStudents(String title, String content, String type, String link);

    PageResult<Notification> findPage(Integer userId, int pageNum, int pageSize);

    int countUnread(Integer userId);

    void markRead(Integer id, Integer userId);

    void markAllRead(Integer userId);

    void delete(Integer id, Integer userId);
}
