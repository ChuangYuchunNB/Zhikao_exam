package com.zhikao.dao;

import com.zhikao.entity.ExamBehavior;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 异常行为日志数据访问接口。
 */
public interface ExamBehaviorDao {

    int insert(ExamBehavior behavior);

    List<ExamBehavior> findByRecordId(Integer recordId);

    /** 监控中心最近行为列表：可按风险等级、关键字筛选 */
    List<ExamBehavior> findRecent(@Param("riskLevel") String riskLevel, @Param("keyword") String keyword,
                                  @Param("limit") int limit);

    int countByRecord(Integer recordId);

    int countAll();
}
