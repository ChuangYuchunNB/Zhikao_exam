package com.zhikao.dao;

import com.zhikao.entity.ExamRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 考试记录（答卷）数据访问接口。
 */
public interface ExamRecordDao {

    ExamRecord findById(Integer id);

    ExamRecord findByExamAndUser(@Param("examId") Integer examId, @Param("userId") Integer userId);

    int insert(ExamRecord record);

    int updateAnswers(@Param("id") Integer id, @Param("answersJson") String answersJson);

    /** 交卷/自动交卷：更新提交时间、状态、客观分、主观分、总分、是否及格、作答 JSON */
    int updateSubmit(ExamRecord record);

    /** 行为风控统计更新：切屏次数、离开秒数、风险等级、是否异常 */
    int updateBehavior(@Param("id") Integer id, @Param("switchCount") int switchCount,
                       @Param("awaySeconds") int awaySeconds, @Param("riskLevel") String riskLevel,
                       @Param("abnormal") int abnormal);

    /** 教师阅卷：更新主观分、总分、是否及格、状态 */
    int updateGrade(ExamRecord record);

    List<ExamRecord> findPage(@Param("examId") Integer examId, @Param("status") Integer status,
                              @Param("riskLevel") String riskLevel, @Param("keyword") String keyword,
                              @Param("userId") Integer userId, @Param("offset") int offset, @Param("limit") int limit);

    int count(@Param("examId") Integer examId, @Param("status") Integer status,
              @Param("riskLevel") String riskLevel, @Param("keyword") String keyword, @Param("userId") Integer userId);

    List<ExamRecord> findInProgress();

    List<ExamRecord> findRecentByUser(@Param("userId") Integer userId, @Param("limit") int limit);

    int countAll();

    int countByStatus(Integer status);

    int countByExam(Integer examId);
}
