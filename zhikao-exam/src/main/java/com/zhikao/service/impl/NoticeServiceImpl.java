package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.NoticeDao;
import com.zhikao.dao.impl.NoticeDaoImpl;
import com.zhikao.entity.Notice;
import com.zhikao.service.NoticeService;
import com.zhikao.util.WebUtil;

import java.util.Arrays;
import java.util.List;

/**
 * 公告业务实现。
 */
public class NoticeServiceImpl implements NoticeService {

    private static final List<String> CATEGORIES = Arrays.asList("考试安排", "系统公告", "政策通知");

    private final NoticeDao noticeDao = new NoticeDaoImpl();

    @Override
    public PageResult<Notice> findPage(String keyword, String category, Integer status, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        String kw = WebUtil.trim(keyword);
        String cat = WebUtil.trim(category);
        int total = noticeDao.count(kw.isEmpty() ? null : kw, cat.isEmpty() ? null : cat, status);
        List<Notice> list = noticeDao.findPage(kw.isEmpty() ? null : kw, cat.isEmpty() ? null : cat, status, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public Notice getPublished(Integer id) {
        Notice notice = id == null ? null : noticeDao.findById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw new BusinessException("公告不存在或已下架");
        }
        noticeDao.incrementViews(id);
        notice.setViews((notice.getViews() == null ? 0 : notice.getViews()) + 1);
        return notice;
    }

    @Override
    public Notice getById(Integer id) {
        return id == null ? null : noticeDao.findById(id);
    }

    @Override
    public void save(Notice notice) {
        if (notice == null) {
            throw new BusinessException("公告信息不能为空");
        }
        String title = WebUtil.trim(notice.getTitle());
        if (title.length() < 4 || title.length() > 120) {
            throw new BusinessException("公告标题需为 4~120 个字符");
        }
        String category = WebUtil.trim(notice.getCategory());
        if (!CATEGORIES.contains(category)) {
            throw new BusinessException("公告分类不正确");
        }
        String content = WebUtil.trim(notice.getContent());
        if (content.length() < 10) {
            throw new BusinessException("公告正文不能少于 10 个字符");
        }
        if (content.length() > 20000) {
            throw new BusinessException("公告正文不能超过 20000 个字符");
        }
        notice.setTitle(title);
        notice.setCategory(category);
        notice.setContent(content);
        notice.setTop(notice.getTop() != null && notice.getTop() == 1 ? 1 : 0);
        notice.setStatus(notice.getStatus() != null && notice.getStatus() == 0 ? 0 : 1);
        if (notice.getId() == null) {
            noticeDao.insert(notice);
        } else {
            if (noticeDao.findById(notice.getId()) == null) {
                throw new BusinessException("公告不存在或已被删除");
            }
            noticeDao.update(notice);
        }
    }

    @Override
    public void delete(Integer id) {
        if (id == null || noticeDao.findById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        noticeDao.delete(id);
    }

    @Override
    public List<Notice> latest(int limit) {
        return noticeDao.findLatest(limit);
    }
}
