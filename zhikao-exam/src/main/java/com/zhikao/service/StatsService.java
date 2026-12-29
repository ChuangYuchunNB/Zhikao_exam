package com.zhikao.service;

import com.zhikao.entity.vo.NameValue;
import com.zhikao.entity.vo.TrendStat;

import java.util.List;
import java.util.Map;

/**
 * 数据看板统计业务接口。
 */
public interface StatsService {

    /** 总览指标：学生数、题目数、考试数、考试人次、待阅卷、异常数、平均分、及格率等 */
    Map<String, Object> overview();

    /** 各科目启用题目数量分布 */
    List<NameValue> subjectQuestionStats();

    /** 近 7 天交卷人次与平均分（无数据的日期补 0） */
    List<TrendStat> trend7();

    /** 答卷风险等级分布（正常 / 警告 / 高风险） */
    List<NameValue> riskDistribution();

    /** 已完成答卷成绩分段分布 */
    List<NameValue> scoreDistribution();
}
