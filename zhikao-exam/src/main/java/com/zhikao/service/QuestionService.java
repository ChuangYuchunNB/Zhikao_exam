package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.Question;

import java.util.List;

/**
 * 题库业务接口：题目分页、增删改与组卷选题。
 */
public interface QuestionService {

    PageResult<Question> findPage(Integer subjectId, Integer type, Integer difficulty, String keyword, int pageNum, int pageSize);

    Question getById(Integer id);

    void save(Question question);

    void delete(Integer id);

    List<Question> findForPaper(Integer subjectId, Integer type, Integer difficulty, String keyword);

    int countAll();
}
