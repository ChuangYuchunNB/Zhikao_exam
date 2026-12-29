package com.zhikao.entity.vo;

import java.math.BigDecimal;

/**
 * 近 7 天考试趋势统计项：日期、交卷人次、平均分。
 */
public class TrendStat {

    private String statDate;
    private long count;
    private BigDecimal avgScore;

    public TrendStat() {
    }

    public TrendStat(String statDate, long count, BigDecimal avgScore) {
        this.statDate = statDate;
        this.count = count;
        this.avgScore = avgScore;
    }

    public String getStatDate() { return statDate; }
    public void setStatDate(String statDate) { this.statDate = statDate; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
    public BigDecimal getAvgScore() { return avgScore; }
    public void setAvgScore(BigDecimal avgScore) { this.avgScore = avgScore; }
}
