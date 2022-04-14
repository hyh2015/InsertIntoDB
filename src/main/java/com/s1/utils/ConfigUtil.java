package com.s1.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ConfigUtil {
    private static final Logger LOG = LoggerFactory.getLogger(ConfigUtil.class);

    String url = PropertiesUtil.DB_URL;
    String tableName = PropertiesUtil.TABLE_NAME;
    int commitSize = Integer.parseInt(PropertiesUtil.COMMIT_SIZE);
    ArrayList<String> oracleSchema = new ArrayList<>();

    public L2OConfig getL2OConfig() throws SQLException {
        //获取insert语句
        Connection connection = DBUtil.getInstance().getConnection();
        String insertSql = getInsertSql(connection);
        //获取表column type
        setOacleColumnType(connection);
        connection.close();
        //1.封装L2OConfig
        L2OConfig.Builder builder = L2OConfig.builder()
                .jdbcUrl(url)
                .commitSize(commitSize)
                .insertSql(insertSql)
                .oracleSchema(oracleSchema)
                .tableName(tableName);
        L2OConfig config = builder.build();
        return config;
    }

    private String getInsertSql(Connection connection) {
        StringBuilder sql = new StringBuilder(String.format("INSERT INTO %s(", tableName));
        ArrayList<String> oracleColumnNameList = getOracleColumnName(connection);
        for (int i = 0; i < oracleColumnNameList.size(); i++) {
            sql.append(oracleColumnNameList.get(i));
            if (i != oracleColumnNameList.size() - 1) {
                sql.append(", ");
            } else {
                sql.append(") VALUES(");
            }
        }
        for (int i = 0; i < oracleColumnNameList.size(); i++) {
            if (i != oracleColumnNameList.size() - 1) {
                sql.append("?, ");
            } else {
                sql.append("?)");
            }
        }
        return sql.toString();
    }


    private ArrayList<String> getOracleColumnName(Connection connection) {
        List<Map<String, String>> oracleSchemaList = getOracleSchemaList(connection);
        ArrayList<String> columnNameList = new ArrayList<>();
        for (Map<String, String> map : oracleSchemaList) {
            if (map.get("COLUMN_DEF") == null) {
                columnNameList.add(map.get("COLUMN_NAME"));
            }
        }
        return columnNameList;
    }

    private void setOacleColumnType(Connection connection) {
        List<Map<String, String>> oracleSchemaList = getOracleSchemaList(connection);
        for (Map<String, String> map : oracleSchemaList) {
            String typeName = map.get("TYPE_NAME").toString();
            switch (typeName) {
                case "VARCHAR":
                case "VARCHAR2":
                case "CHAR":
                case "CLOB":
                    oracleSchema.add("STRING");
                    break;
                case "NUMBER":
                    oracleSchema.add("DOUBLE");
                    break;
                case "DATE":
                    oracleSchema.add("DATE");
                    break;
                default:
                    oracleSchema.add("STRING");
            }
        }
    }

    private List<Map<String, String>> getOracleSchemaList(Connection connection) {
        List<Map<String, String>> result = new ArrayList<>();
        try {
            DatabaseMetaData dbmt = connection.getMetaData();
            ResultSet rs = dbmt.getTables(null, "%", tableName, new String[]{"TABLE"});
            while (rs.next()) {
                String table_name = rs.getString("TABLE_NAME");
                if (tableName.equals(table_name)) {
                    ResultSet rs2 = connection.getMetaData().getColumns(null, getUserName(connection), table_name.toUpperCase(), "%");
                    int columnCount = rs2.getMetaData().getColumnCount();
                    while (rs2.next()) {
                        Map<String, String> map = new HashMap<>();
                        for (int i = 0; i < columnCount; i++) {
                            map.put(rs2.getMetaData().getColumnName(i + 1), rs2.getString(i + 1));
                        }
                        result.add(map);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private String getUserName(Connection connection) throws Exception {
        String userName = connection.getMetaData().getUserName();
        if (userName == null || userName.length() == 0) {
            throw new Exception("ORACLE USERNAME IS INVALID!");
        }
        return userName.toUpperCase();
    }


}
