package com.s1.l2pg;

import com.google.common.base.Splitter;
import com.s1.utils.DBUtil;
import com.s1.utils.PropertiesUtil;
import com.s1.utils.TimeRecord;
import org.apache.commons.io.IOUtils;
import org.postgresql.PGConnection;
import org.postgresql.bulkload.BulkloadManager;
import org.postgresql.bulkload.BulkloadProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class L2PG {

    private static final Logger LOG = LoggerFactory.getLogger(L2PG.class);

    private long insertTime = 0L;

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
