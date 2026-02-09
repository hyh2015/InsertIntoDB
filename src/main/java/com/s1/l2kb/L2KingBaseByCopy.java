package com.s1.l2kb;

import com.kingbase8.KBConnection;
import com.kingbase8.copy.CopyManager;
import com.s1.l2pg.L2PGByCopy;
import com.s1.utils.DBUtil;
import com.s1.utils.PropertiesUtil;
import com.s1.utils.TimeRecord;
import org.apache.commons.io.IOUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

public class L2KingBaseByCopy {
    private static final Logger LOG = LoggerFactory.getLogger(L2PGByCopy.class);

    private long insertTime = 0L;

    public void startWriteWithVastDataCopyIn(File file) {
        long record = 0L;
        Connection connection = null;
        BufferedReader br = null;
        FileInputStream fis = null;
        String line = null;
        StringBuilder buffer = new StringBuilder();
        String sql = String.format("copy %s from stdin (format 'csv')", PropertiesUtil.TABLE_NAME);
        long start = System.currentTimeMillis();
        try {
            fis = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fis, "utf-8"));

            connection = DBUtil.getInstance().getConnection();

            CopyManager copyManager = ((KBConnection) connection).getCopyAPI();
            while ((line = br.readLine()) != null) {
                record++;
                buffer.append(line).append("\n");
                if (record % 100000 == 0) {
                    doCopyIn(copyManager, sql, buffer);
                    buffer.delete(0, buffer.length());
                }
            }
            if (buffer.length() != 0) {
                doCopyIn(copyManager, sql, buffer);
            }
            buffer.delete(0, buffer.length());
            long end = System.currentTimeMillis();
            double cost = (end - start) / 1000.0;
            LOG.info(String.format("File [%s] finished! executeBatch cost[%s]", file.toString(), cost));
            TimeRecord.getInstance().getFileRecord().add(insertTime);
        } catch (Exception e) {
            LOG.error(e.getMessage());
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
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
        }
    }

    private void doCopyIn(CopyManager copyManager, String sql, StringBuilder buffer) throws SQLException {
        InputStream is = IOUtils.toInputStream(buffer.toString(), StandardCharsets.UTF_8);
        try {
            long start = System.currentTimeMillis();
            copyManager.copyIn(sql, is);
            long end = System.currentTimeMillis();
            long cost = end - start;
            insertTime += cost;
        } catch (IOException e) {
            e.printStackTrace();
            LOG.error("行解析错误：" + e.getMessage());
        }
    }


}
