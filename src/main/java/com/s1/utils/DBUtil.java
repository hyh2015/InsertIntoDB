package com.s1.utils;

import com.alibaba.druid.pool.DruidDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final Logger LOG = LoggerFactory.getLogger(DBUtil.class);
    private DruidDataSource dataSource;
    private static DBUtil instance;


    private DBUtil() {
//        try {
////            initDataSource();
//        } catch (SQLException throwables) {
//            throwables.printStackTrace();
//        }
    }

    public static DBUtil getInstance() {
        if (null != instance) {
            return  instance;
        } else {
            synchronized (DBUtil.class) {
                if (null == instance) {
                    instance = new DBUtil();
                    return instance;
                } else {
                    return instance;
                }
            }
        }
    }

    private void initDataSource() throws SQLException {

        dataSource = new DruidDataSource();
        dataSource.setUsername(PropertiesUtil.DB_USER);
        dataSource.setPassword(PropertiesUtil.DB_PASSWORD);
        dataSource.setUrl(PropertiesUtil.DB_URL);
        dataSource.setDriverClassName(PropertiesUtil.DB_DRIVER);
        dataSource.setMaxWait(60000);
        dataSource.setInitialSize(30);
        dataSource.setMaxActive(50);
        dataSource.setConnectionErrorRetryAttempts(3);
        dataSource.init();
    }



    public Connection getConnection() {
        Connection connection = null;
        try {
//            Class.forName("oracle.jdbc.driver.OracleDriver");
            Class.forName(PropertiesUtil.DB_DRIVER);
            connection = DriverManager.getConnection(PropertiesUtil.DB_URL, PropertiesUtil.DB_USER, PropertiesUtil.DB_PASSWORD);
        } catch (Exception e) {
            LOG.error("connect failed", e);
        }
        return connection;
    }
}
