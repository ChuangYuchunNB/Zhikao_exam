package com.zhikao.service.impl;

import com.zhikao.entity.vo.NameValue;
import com.zhikao.entity.vo.TrendStat;
import com.zhikao.service.StatsService;
import com.zhikao.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据看板统计实现：直接调用 StatsMapper 中的聚合 SQL，并在 Java 层补齐缺失日期与分类。
 */
public class StatsServiceImpl implements StatsService {

    private static final String NS = "com.zhikao.dao.StatsDao";

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> map;
        try (SqlSession session = MyBatisUtil.openSession()) {
            map = session.selectOne(NS + ".overview");
        }
        if (map == null) {
            map = new HashMap<>();
        }
        long completed = asLong(map.get("completedCount"));
        long passed = asLong(map.get("passedCount"));
        double passRate = completed > 0 ? Math.round(passed * 1000.0 / completed) / 10.0 : 0.0;
        map.put("passRate", passRate);
        return map;
    }

    @Override
    public List<NameValue> subjectQuestionStats() {
        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.selectList(NS + ".countQuestionBySubject");
        }
    }

    @Override
    public List<TrendStat> trend7() {
        Map<String, TrendStat> byDate = new HashMap<>();
        try (SqlSession session = MyBatisUtil.openSession()) {
            for (TrendStat t : session.<TrendStat>selectList(NS + ".countRecordTrend")) {
                if (t.getAvgScore() == null) {
                    t.setAvgScore(BigDecimal.ZERO);
                }
                byDate.put(t.getStatDate(), t);
            }
        }
        SimpleDateFormat fmt = new SimpleDateFormat("MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -6);
        List<TrendStat> list = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            String day = fmt.format(cal.getTime());
            TrendStat stat = byDate.get(day);
            list.add(stat != null ? stat : new TrendStat(day, 0, BigDecimal.ZERO));
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return list;
    }

    @Override
    public List<NameValue> riskDistribution() {
        Map<String, Long> counts = new HashMap<>();
        try (SqlSession session = MyBatisUtil.openSession()) {
            for (NameValue nv : session.<NameValue>selectList(NS + ".countRiskDistribution")) {
                counts.put(nv.getName(), nv.getValue());
            }
        }
        List<NameValue> list = new ArrayList<>();
        for (String name : Arrays.asList("正常", "警告", "高风险")) {
            list.add(new NameValue(name, counts.containsKey(name) ? counts.get(name) : 0L));
        }
        return list;
    }

    @Override
    public List<NameValue> scoreDistribution() {
        Map<String, Long> counts = new HashMap<>();
        try (SqlSession session = MyBatisUtil.openSession()) {
            for (NameValue nv : session.<NameValue>selectList(NS + ".countScoreDistribution")) {
                counts.put(nv.getName(), nv.getValue());
            }
        }
        List<NameValue> list = new ArrayList<>();
        for (String name : Arrays.asList("90-100", "80-89", "70-79", "60-69", "60以下")) {
            list.add(new NameValue(name, counts.containsKey(name) ? counts.get(name) : 0L));
        }
        return list;
    }

    private long asLong(Object value) {
        if (value == null) {
            return 0L;
        }
        return value instanceof Number ? ((Number) value).longValue() : Long.parseLong(value.toString());
    }
}
