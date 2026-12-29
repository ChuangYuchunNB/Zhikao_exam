package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.ExamBehavior;
import com.zhikao.entity.ExamRecord;
import com.zhikao.entity.Question;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 答卷与考务核心业务接口：开考、自动保存、异常行为风控、交卷判分、阅卷与成绩查询。
 */
public interface RecordService {

    /** 开始考试：校验时间窗口与重复作答，创建或返回进行中的答卷 */
    ExamRecord startExam(Integer examId, Integer userId);

    ExamRecord getRecord(Integer recordId);

    /** 查询某考生在某场考试中的答卷（不存在返回 null） */
    ExamRecord getRecordByExam(Integer examId, Integer userId);

    /** 获取答卷并校验归属（admin=true 时跳过归属校验） */
    ExamRecord getOwnedRecord(Integer recordId, Integer userId, boolean admin);

    /** 剩余作答秒数（时长与考试结束时间取较早者） */
    long remainingSeconds(ExamRecord record);

    /** 答题页题目：去除答案与解析，并回填已保存的作答 */
    List<Question> buildPaperQuestions(ExamRecord record);

    /** 成绩解析页题目：回填考生作答与客观题判分结果 */
    List<Question> buildResultQuestions(ExamRecord record);

    void saveAnswers(Integer recordId, Integer userId, String answersJson);

    /** 上报异常行为并更新风险等级；切屏超过上限时服务端自动交卷 */
    Map<String, Object> reportBehavior(Integer recordId, Integer userId, String type, String detail, int awaySeconds);

    /** 交卷（auto=true 表示超时或超限自动交卷），事务内完成判分、错题收录 */
    ExamRecord submitExam(Integer recordId, Integer userId, String answersJson, boolean auto);

    /** 教师阅卷：录入主观题得分并结算总分 */
    void grade(Integer recordId, Map<Integer, BigDecimal> subjectiveScores);

    PageResult<ExamRecord> findMyRecords(Integer userId, int pageNum);

    PageResult<ExamRecord> findPage(Integer examId, Integer status, String riskLevel, String keyword, Integer userId, int pageNum, int pageSize);

    List<ExamBehavior> listBehaviors(Integer recordId);

    List<ExamBehavior> recentBehaviors(String riskLevel, String keyword, int limit);

    List<ExamRecord> findInProgress();

    /** 结束考试时强制提交该考试下所有进行中的答卷 */
    void finishExamRecords(Integer examId);

    /** 收卷：将已超时的进行中答卷自动提交 */
    void syncExpired();
}
