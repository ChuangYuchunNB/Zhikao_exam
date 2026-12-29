package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.Notice;

import java.util.List;

/**
 * 公告业务接口。
 */
public interface NoticeService {

    PageResult<Notice> findPage(String keyword, String category, Integer status, int pageNum, int pageSize);

    /** 前台查看公告详情：仅已发布公告可见，并累加浏览量 */
    Notice getPublished(Integer id);

    Notice getById(Integer id);

    void save(Notice notice);

    void delete(Integer id);

    List<Notice> latest(int limit);
}
