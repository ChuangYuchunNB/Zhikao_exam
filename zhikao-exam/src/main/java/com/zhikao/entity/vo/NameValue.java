package com.zhikao.entity.vo;

/**
 * 通用“名称-数值”统计项：用于图表数据的饼图 / 柱状图系列。
 */
public class NameValue {

    private String name;
    private long value;

    public NameValue() {
    }

    public NameValue(String name, long value) {
        this.name = name;
        this.value = value;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getValue() { return value; }
    public void setValue(long value) { this.value = value; }
}
