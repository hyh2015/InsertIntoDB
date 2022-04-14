package com.s1.l2o;

import com.s1.utils.DBUtil;
import com.s1.utils.L2OConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

public class L2O {
    private static final Logger LOG = LoggerFactory.getLogger(L2O.class);

    public void readLocalFile(File file, L2OConfig config) {
        LOG.info(String.format("Start read file [%s]", file.toString()));
        String insetSql = config.getInsetSql();
        ArrayList<String> oracleSchema = config.getOracleSchema();
        int commitSize = config.getCommitSize();
        long record = 0L;
        Connection connection = null;
        PreparedStatement pstm = null;
        BufferedReader br = null;
        FileInputStream fis = null;
        String line = null;
        try {
            connection = DBUtil.getInstance().getConnection();
            connection.setAutoCommit(false);
            connection.createStatement().execute("alter session set nls_date_format='YYYYMMDDHH24MISS'");
            pstm = connection.prepareStatement(insetSql);
            fis = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fis, "utf-8"));
            while ((line = br.readLine()) != null) {
                boolean isAdd = true;
                String[] split = line.split(",", -1);
                for (int i = 0; i < oracleSchema.size(); i++) {
                    try {
                        switch (oracleSchema.get(i)) {
                            case "STRING" : pstm.setString(i + 1, split[i]);
                                break;
                            case "DOUBLE" : pstm.setDouble(i + 1, Double.parseDouble(split[i]));
                                break;
                            case "DATE" : pstm.setString(i + 1, split[i]);
                                break;
                            default:
                                LOG.error("unsupport type!");
                                throw new Exception("unsupport!");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        isAdd = false;
                        break;
                    }
                }
                if (isAdd) {
                    pstm.addBatch();
                    record++;
                }
                if (record % commitSize == 0) {
                    pstm.executeBatch();
                    connection.commit();
                }
            }
            pstm.executeBatch();
            connection.commit();
            LOG.info(String.format("File [%s] finished!", file.toString()));
        } catch (Exception throwables) {
            throwables.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (pstm != null) {
                try {
                    pstm.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
        }
    }
}
