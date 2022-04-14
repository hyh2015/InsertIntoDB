package com.s1.utils;

import java.util.ArrayList;

/**
 * 入库信息
 */
public class L2OConfig {
    private final String tableName;
    private final String insetSql;
    private final String jdbcUrl;
    private final int commitSize;
    private final ArrayList<String> oracleSchema;

    L2OConfig(String tableName, String insetSql, String jdbcUrl, int commitSize, ArrayList<String> oracleSchema) {
        this.tableName = tableName;
        this.insetSql = insetSql;
        this.jdbcUrl = jdbcUrl;
        this.commitSize = commitSize;
        this.oracleSchema = oracleSchema;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        String tableName;
        String insertSql;
        String jdbcUrl;
        int commitSize;
        ArrayList<String> oracleSchema;

        public Builder commitSize(int commitSize) {
            this.commitSize = commitSize;
            return this;
        }

        public  Builder tableName(String tableName) {
            this.tableName = tableName;
            return this;
        }

        public   Builder insertSql(String insertSql) {
            this.insertSql = insertSql;
            return this;
        }

        public  Builder jdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
            return this;
        }

        public Builder oracleSchema(ArrayList<String> oracleSchema) {
            this.oracleSchema = oracleSchema;
            return this;
        }

        public L2OConfig build() {
            return new L2OConfig(tableName, insertSql, jdbcUrl, commitSize, oracleSchema);
        }


    }

    public String getTableName() {
        return tableName;
    }

    public String getInsetSql() {
        return insetSql;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public int getCommitSize() {
        return commitSize;
    }

    public ArrayList<String> getOracleSchema() {
        return oracleSchema;
    }
}
