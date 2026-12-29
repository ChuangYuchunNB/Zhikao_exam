package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.Exam;
import com.zhikao.entity.Question;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 考试业务接口：考试管理、组卷、发布与结束、考试大厅查询。
 */
public interface ExamService {

    PageResult<Exam> findPage(String keyword, Integer subjectId, Integer status, int pageNum, int pageSize);

    Exam getById(Integer id);

    /** 保存考试与组卷结果（id 为空新增，否则修改；仅草稿可修改） */
    void save(Exam exam, List<Integer> questionIds, Map<Integer, BigDecimal> scoreMap);

    List<Question> getQuestions(Integer examId);

    void publish(Integer examId);

    void finish(Integer examId);

    void delete(Integer examId);

    List<Exam> findOngoing(Integer userId, int limit);

    PageResult<Exam> findHall(String keyword, Integer subjectId, String state, Integer userId, int pageNum, int pageSize);

    /** 根据状态与当前时间计算展示状态：draft / upcoming / ongoing / ended */
    String stateOf(Exam exam);
}
