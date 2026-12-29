package com.zhikao.util;

import com.alibaba.druid.pool.DruidDataSource;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSourceFactory;

/**
 * 让 MyBatis 使用 Druid 连接池作为数据源。
 * 在 mybatis-config.xml 中通过 type="com.zhikao.util.DruidDataSourceFactory" 引用。
 */
public class DruidDataSourceFactory extends UnpooledDataSourceFactory {

    public DruidDataSourceFactory() {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setInitialSize(5);
        dataSource.setMinIdle(5);
        dataSource.setMaxActive(20);
        dataSource.setMaxWait(10000);
        dataSource.setValidationQuery("SELECT 1");
        this.dataSource = dataSource;
    }
}
