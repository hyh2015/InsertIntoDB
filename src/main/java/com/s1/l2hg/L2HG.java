package com.s1.l2hg;

import com.highgo.jdbc.PGConnection;
import com.highgo.jdbc.bulkload.BulkloadManager;
import com.s1.utils.DBUtil;
import com.s1.utils.FileReader;
import com.s1.utils.PropertiesUtil;
import com.s1.utils.TimeRecord;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class L2HG {
    private static final Logger LOG = LoggerFactory.getLogger(L2HG.class);

    private long insertTime = 0L;

    public void startWriteWithHighgoBulkload(File file) {
        LOG.info(String.format("start read [%s]", file.getName()));

        long record = 0L;
        Connection connection = null;
        BufferedReader br = null;
        FileInputStream fis = null;
        String line = null;
        StringBuilder buffer = new StringBuilder();

        long start = System.currentTimeMillis();

        try {
            connection = DBUtil.getInstance().getConnection();
            BulkloadManager bulkloadAPI = ((PGConnection) connection).getBulkloadAPI();
            bulkloadAPI.setBulkloadInfo(initBulkLoadInfo(PropertiesUtil.TABLE_NAME, PropertiesUtil.PARSE_BADFILE, PropertiesUtil.DUPLICATE_BADFILE));

            fis = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fis, "utf-8"));


            while ((line = br.readLine()) != null) {
                record++;
                buffer.append(line).append("\n");
                if (record % 100000 == 0) {
                    doBulkload(bulkloadAPI, buffer);
                    buffer.delete(0, buffer.length());
                }

            }

//            FileInputStream aFile = new FileInputStream(file);
//            FileChannel channel = aFile.getChannel();
//            FileReader fileReader = new FileReader(channel, "utf-8", 4 * 1024);
//
//            while ((line = fileReader.readline()) != null) {
//                record++;
//                buffer.append(line).append("\n");
//                if (record % 100000 == 0) {
//                    doBulkload(bulkloadAPI, buffer);
//                    buffer.delete(0, buffer.length());
//                }
//            }
//
//            fileReader.close();

            if (buffer.length() != 0) {
                doBulkload(bulkloadAPI, buffer);
            }

            buffer.delete(0, buffer.length());


        } catch (SQLException e) {
            LOG.error(e.getMessage());
        } catch (UnsupportedEncodingException e) {
            LOG.error(e.getMessage());
        } catch (FileNotFoundException e) {
            LOG.error(e.getMessage());
        } catch (IOException e) {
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

        long end = System.currentTimeMillis();
        double cost = (end - start) / 1000.0;
        LOG.info(String.format("File [%s] finished! executeBatch cost[%s]", file.toString(), cost));
        TimeRecord.getInstance().getFileRecord().add(insertTime);

    }

    private void doBulkload(BulkloadManager bulkloadAPI, StringBuilder buffer) throws IOException, SQLException {
        InputStream is = IOUtils.toInputStream(buffer.toString(), StandardCharsets.UTF_8);
        long start = System.currentTimeMillis();
        bulkloadAPI.bulkloadIn(is);
        long end = System.currentTimeMillis();
        long cost = end - start;
        insertTime += cost;
    }

    /**
     * hg bulkload参数配置
     */
    private Properties initBulkLoadInfo(String tableName, String parseBadfile, String duplicateBadfile) {
        Properties bulkloadInfo = new Properties();

        bulkloadInfo.put("INPUT", "stdin");
        bulkloadInfo.put("PARSE_BADFILE", parseBadfile + tableName);
        bulkloadInfo.put("LIMIT", "INFINITE");
        bulkloadInfo.put("PARSE_ERRORS", "0");
        bulkloadInfo.put("CHECK_CONSTRAINTS", "NO");
        bulkloadInfo.put("TYPE", "CSV");
        bulkloadInfo.put("SKIP", "0");
        bulkloadInfo.put("DELIMITER", ",");
        bulkloadInfo.put("QUOTE", "\"");
        bulkloadInfo.put("ESCAPE", "\"");
        bulkloadInfo.put("OUTPUT", tableName);
//        bulkloadInfo.put("MULTI_PROCESS", "0");
        bulkloadInfo.put("VERBOSE", "NO");
        bulkloadInfo.put("WRITER", "PARALLEL");
//        bulkloadInfo.put("WRITER", "DIRECT");
        bulkloadInfo.put("DUPLICATE_BADFILE", duplicateBadfile + tableName);
        bulkloadInfo.put("DUPLICATE_ERRORS", "0");
        bulkloadInfo.put("ON_DUPLICATE_KEEP", "NEW");
        bulkloadInfo.put("TRUNCATE", "NO");
        return bulkloadInfo;
    }
}
