package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.NotificationDao;
import com.zhikao.dao.UserDao;
import com.zhikao.dao.impl.NotificationDaoImpl;
import com.zhikao.dao.impl.UserDaoImpl;
import com.zhikao.entity.Notification;
import com.zhikao.service.NotificationService;

import java.util.List;

/**
 * 站内消息业务实现：支持向单个用户推送与向全体学生群发。
 */
public class NotificationServiceImpl implements NotificationService {

    private final NotificationDao notificationDao = new NotificationDaoImpl();
    private final UserDao userDao = new UserDaoImpl();

    @Override
    public void push(Integer userId, String title, String content, String type, String link) {
        if (userId == null) {
            return;
        }
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(cut(title, 100));
        n.setContent(cut(content, 500));
        n.setType(type == null ? "SYSTEM" : type);
        n.setLink(cut(link, 200));
        notificationDao.insert(n);
    }

    @Override
    public void pushToStudents(String title, String content, String type, String link) {
        for (Integer userId : userDao.findStudentIds()) {
            push(userId, title, content, type, link);
        }
    }

    @Override
    public PageResult<Notification> findPage(Integer userId, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        int total = notificationDao.countByUser(userId);
        List<Notification> list = notificationDao.findPageByUser(userId, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public int countUnread(Integer userId) {
        return notificationDao.countUnread(userId);
    }

    @Override
    public void markRead(Integer id, Integer userId) {
        if (id != null) {
            notificationDao.markRead(id, userId);
        }
    }

    @Override
    public void markAllRead(Integer userId) {
        notificationDao.markAllRead(userId);
    }

    @Override
    public void delete(Integer id, Integer userId) {
        if (id == null || notificationDao.delete(id, userId) == 0) {
            throw new BusinessException("消息不存在或已被删除");
        }
    }

    private String cut(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
