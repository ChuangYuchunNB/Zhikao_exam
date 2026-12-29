package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.WrongQuestion;

/**
 * 错题本业务接口。
 */
public interface WrongQuestionService {

    PageResult<WrongQuestion> findPage(Integer userId, Integer subjectId, int pageNum, int pageSize);

    void remove(Integer id, Integer userId);

    int count(Integer userId);
}
