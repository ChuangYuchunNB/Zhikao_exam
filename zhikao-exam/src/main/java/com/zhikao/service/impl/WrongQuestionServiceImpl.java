package com.zhikao.service.impl;

import com.zhikao.common.BusinessException;
import com.zhikao.common.PageResult;
import com.zhikao.dao.WrongQuestionDao;
import com.zhikao.dao.impl.WrongQuestionDaoImpl;
import com.zhikao.entity.WrongQuestion;
import com.zhikao.service.WrongQuestionService;

import java.util.List;

/**
 * 错题本业务实现。
 */
public class WrongQuestionServiceImpl implements WrongQuestionService {

    private final WrongQuestionDao wrongQuestionDao = new WrongQuestionDaoImpl();

    @Override
    public PageResult<WrongQuestion> findPage(Integer userId, Integer subjectId, int pageNum, int pageSize) {
        int page = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);
        int total = wrongQuestionDao.count(userId, subjectId);
        List<WrongQuestion> list = wrongQuestionDao.findPage(userId, subjectId, (page - 1) * size, size);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void remove(Integer id, Integer userId) {
        if (id == null || wrongQuestionDao.delete(id, userId) == 0) {
            throw new BusinessException("错题不存在或已被移除");
        }
    }

    @Override
    public int count(Integer userId) {
        return wrongQuestionDao.countByUser(userId);
    }
}
