package com.s1.l2vd;

import com.google.common.base.Splitter;
import com.s1.utils.DBUtil;
import com.s1.utils.PropertiesUtil;
import com.s1.utils.TimeRecord;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.postgresql.PGConnection;
import org.postgresql.bulkload.BulkloadManager;
import org.postgresql.bulkload.BulkloadProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class L2VD {
    private static final Logger LOG = LoggerFactory.getLogger(L2VD.class);

    private long insertTime = 0L;

    public void startWriteWithVastDataBulkload(File file) {
        long record = 0L;
        Connection connection = null;
        BufferedReader br = null;
        FileInputStream fis = null;
        String line = null;
        StringBuilder buffer = new StringBuilder();

        long start = System.currentTimeMillis();
        try {
            fis = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fis, "utf-8"));

            connection = DBUtil.getInstance().getConnection();

            BulkloadManager bulkloadAPI = ((PGConnection) connection).getBulkloadAPI();
            bulkloadAPI.setBulkloadInfo(initVastDataBulkLoadInfo(PropertiesUtil.TABLE_NAME, PropertiesUtil.PARSE_BADFILE));
            while ((line = br.readLine()) != null) {
                record++;
                buffer.append(line).append("\n");
                if (record % 100000 == 0) {
                    doBulkload(bulkloadAPI, buffer);
                    buffer.delete(0, buffer.length());
                }
            }
            if (buffer.length() != 0) {
                doBulkload(bulkloadAPI, buffer);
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

    private void doBulkload(org.postgresql.bulkload.BulkloadManager bulkloadAPI, String line) throws
            IOException, SQLException {
        List<String> rawData = Splitter.on(",").splitToList(line);
//
//
//                bulkloadAPI.setDate(1, DateUtils.parseDate(rawData.get(0), "yyyyMMddHHmmss"));
//                bulkloadAPI.setString(2, rawData.get(1));
//                bulkloadAPI.setString(3, rawData.get(2));
//                bulkloadAPI.setString(4, rawData.get(3));
//                bulkloadAPI.setString(5, rawData.get(4));
//                bulkloadAPI.setString(6, rawData.get(5));
//                bulkloadAPI.setString(7, rawData.get(6));
//                bulkloadAPI.setString(8, rawData.get(7));
//                bulkloadAPI.addBatch();
//                if (record % 100000 == 0) {
//                    bulkloadAPI.executeBatch();
//                }
    }

    private void doBulkload(BulkloadManager bulkloadAPI, StringBuilder buffer) throws
            IOException, SQLException {
        InputStream is = IOUtils.toInputStream(buffer.toString(), StandardCharsets.UTF_8);
        long start = System.currentTimeMillis();
        bulkloadAPI.bulkloadIn(is);
        long end = System.currentTimeMillis();
        long cost = end - start;
        insertTime += cost;
        is.close();
    }

    private BulkloadProperties initVastDataBulkLoadInfo(String tableName, String parseBadfile) {
        BulkloadProperties bulkloadInfo = new BulkloadProperties();
        bulkloadInfo.put("INPUT", "stdin");
        bulkloadInfo.put("PARSE_BADFILE", parseBadfile);
        bulkloadInfo.put("LIMIT", "INFINITE");
        bulkloadInfo.put("PARSE_ERRORS", "0");
        bulkloadInfo.put("TYPE", "CSV");
        bulkloadInfo.put("SKIP", "0");
        bulkloadInfo.put("OUTPUT", tableName.toLowerCase());
        return bulkloadInfo;
    }
}
