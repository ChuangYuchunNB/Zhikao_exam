package com.zhikao.dao;

import com.zhikao.entity.Notification;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 站内消息数据访问接口。
 */
public interface NotificationDao {

    int insert(Notification notification);

    List<Notification> findPageByUser(@Param("userId") Integer userId, @Param("offset") int offset, @Param("limit") int limit);

    int countByUser(Integer userId);

    int countUnread(Integer userId);

    int markRead(@Param("id") Integer id, @Param("userId") Integer userId);

    int markAllRead(Integer userId);

    int delete(@Param("id") Integer id, @Param("userId") Integer userId);
}
