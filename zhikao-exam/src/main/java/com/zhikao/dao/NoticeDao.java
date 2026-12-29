package com.zhikao.dao;

import com.zhikao.entity.Notice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告数据访问接口。
 */
public interface NoticeDao {

    List<Notice> findPage(@Param("keyword") String keyword, @Param("category") String category,
                          @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    int count(@Param("keyword") String keyword, @Param("category") String category, @Param("status") Integer status);

    Notice findById(Integer id);

    int insert(Notice notice);

    int update(Notice notice);

    int delete(Integer id);

    int incrementViews(Integer id);

    /** 首页展示：置顶优先、按时间倒序 */
    List<Notice> findLatest(@Param("limit") int limit);
}
