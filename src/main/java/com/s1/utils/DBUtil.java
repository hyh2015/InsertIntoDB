package com.s1.utils;

import com.alibaba.druid.pool.DruidDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class DBUtil {
    private static final Logger LOG = LoggerFactory.getLogger(DBUtil.class);
    private DruidDataSource dataSource;
    private static DBUtil instance;

    private Connection connection; // 保存连接实例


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



/*    public Connection getConnection() {
        Connection connection = null;
        try {
//            Class.forName("oracle.jdbc.driver.OracleDriver");
            Class.forName(PropertiesUtil.DB_DRIVER);
            connection = DriverManager.getConnection(PropertiesUtil.DB_URL, PropertiesUtil.DB_USER, PropertiesUtil.DB_PASSWORD);
        } catch (Exception e) {
            LOG.error("connect failed", e);
        }
        return connection;
    }*/


    public synchronized Connection getConnection() {
        try {
            // 如果连接为空或不可用，则重新创建
            if (connection == null || connection.isClosed() || !isConnectionAlive(connection)) {
                LOG.info("Creating new DB connection...");
                Class.forName(PropertiesUtil.DB_DRIVER);
                connection = DriverManager.getConnection(
                        PropertiesUtil.DB_URL,
                        PropertiesUtil.DB_USER,
                        PropertiesUtil.DB_PASSWORD
                );
            }
        } catch (Exception e) {
            LOG.error("connect failed", e);
        }
        return connection;
    }

    /**
     * 探活：执行简单 SQL 验证连接是否可用
     */
    private boolean isConnectionAlive(Connection conn) {
        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.createStatement();
            String validationQuery = getValidationQuery(PropertiesUtil.DB_DRIVER);
            rs = stmt.executeQuery(validationQuery);
            // 如果能成功执行且返回结果，说明连接可用
            return rs.next();
        } catch (SQLException e) {
            LOG.warn("Connection validation failed: {}", e.getMessage());
            return false;
        } finally {
            // 安全关闭资源
            try {
                if (rs != null) rs.close();
            } catch (SQLException ignore) {}
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException ignore) {}
        }
    }


    /**
     * 根据数据库类型选择探活 SQL
     */
    private String getValidationQuery(String driver) {
        if (driver.contains("oracle")) {
            return "SELECT 1 FROM DUAL";
        } else if (driver.contains("mysql")) {
            return "SELECT 1";
        } else if (driver.contains("postgresql") || driver.contains("vastbase") ||
                driver.contains("highgo") || driver.contains("ivory") || driver.contains("kingbase8")) {
            return "SELECT 1";
        } else {
            return "SELECT 1";
        }
    }

}
