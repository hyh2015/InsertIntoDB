package com.s1.l2hm;

import com.s1.utils.DBUtil;
import com.s1.utils.PropertiesUtil;
import com.s1.utils.TimeRecord;
import org.apache.commons.lang3.time.FastDateFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class L2HM {
    private static final Logger LOG = LoggerFactory.getLogger(L2HM.class);

    static FastDateFormat dateFormat;
    static String datetimeFormat = "yyyyMMddHHmmss";
    static TimeZone timeZoner = TimeZone.getTimeZone("GMT+8");

    public void readLocalFile(File file) {

        String tablename = PropertiesUtil.TABLE_NAME;

        dateFormat = FastDateFormat.getInstance(
                datetimeFormat, timeZoner);

        LOG.info(String.format("Start read file [%s]", file.toString()));
//        String insertSql = String.format("INSERT INTO %s(BEGINTIME, USERNUM, IMEI, CALLTYPE, NETID, LAI, CI, IMSI) \n" +
//                "VALUES (?,?,?,?,?,?,?,?)", tablename);
        String insertSql = String.format("INSERT INTO %s(\n" +
                "BEGINTIME,\n" +
                "USERNUM ,\n" +
                "IMEI ,\n" +
                "CALLTYPE ,\n" +
                "NETID ,\n" +
                "LAI ,\n" +
                "CI ,\n" +
                "IMSI ,\n" +
                "START_TIME ,\n" +
                "END_TIME ,\n" +
                "LONGITUDE ,\n" +
                "LATITUDE ,\n" +
                "LACCI ,\n" +
                "TIMESPAN ,\n" +
                "EXTRA_LONGITUDE ,\n" +
                "EXTRA_LATITUDE ,\n" +
                "GEOSPAN ,\n" +
                "ANCHORHASH ,\n" +
                "EXTRA_GEOHASH ,\n" +
                "BD ,\n" +
                "AD ,\n" +
                "USER_ID ,\n" +
                "ADDRESS,\n" +
                "CAR_ID ,\n" +
                "MAC ,\n" +
                "MOBILE_MODE ,\n" +
                "USERNUM1 ,\n" +
                "AREA ,\n" +
                "IPV4 ,\n" +
                "IPV6 ,\n" +
                "MISSION_ID ,\n" +
                "BANKCARD_ID)\n" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", tablename);
        LOG.info(String.format("Insert sql [%s]", insertSql));
        ArrayList<String> oracleSchema = new ArrayList<>();
        oracleSchema.add("DATE");
        for (int i = 0; i < 31; i++) {
            oracleSchema.add("STRING");
        }

        int commitSize = 100000;
        long record = 0L;
        Connection connection = null;
        PreparedStatement pstm = null;
        BufferedReader br = null;
        FileInputStream fis = null;
        String line = null;
        String dbType = PropertiesUtil.DB_TYPE;

        long time = 0L;
        try {
            connection = DBUtil.getInstance().getConnection();
            connection.setAutoCommit(false);

            pstm = connection.prepareStatement(insertSql);
            fis = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fis, "utf-8"));
            if (dbType.equalsIgnoreCase("oracle")) {
                connection.createStatement().execute("alter session set nls_date_format='YYYYMMDDHH24MISS'");
                oracleSchema.set(0, "String");
            }

            long s1 = System.currentTimeMillis();

            while ((line = br.readLine()) != null) {
                boolean isAdd = true;
                String[] split = line.split(",");

                for (int i = 0; i < oracleSchema.size(); i++) {
                    try {
                        switch (oracleSchema.get(i)) {
                            case "STRING" :
                                pstm.setString(i + 1, split[i]);
                                break;
                            case "DOUBLE" :
                                pstm.setDouble(i + 1, Double.parseDouble(split[i]));
                                break;
                            case "DATE" :

                                Date date = dateFormat.parse(split[i]);
                                java.sql.Date sqlDate = new java.sql.Date(date.getTime());
                                pstm.setDate(i + 1, sqlDate);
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
                    long start = System.currentTimeMillis();
                    pstm.executeBatch();
                    connection.commit();
                    long end = System.currentTimeMillis();
                    long bacthTime = end - start;
                    time += bacthTime;
                }
            }

            long start = System.currentTimeMillis();
            pstm.executeBatch();
            connection.commit();
            long end = System.currentTimeMillis();
            long bacthTime = end - start;
            time += bacthTime;
            TimeRecord.getInstance().getFileRecord().add(time);
            long convert = TimeUnit.SECONDS.convert(time, TimeUnit.MILLISECONDS);
//
//            long l = end - s1;
//            long c1 = TimeUnit.SECONDS.convert(l, TimeUnit.MILLISECONDS);

//            LOG.info(String.format("costTime[%s]", time));
//            LOG.info(String.format("costTime[%s]", c1));

            LOG.info(String.format("File [%s] finished! executeBatch cost[%s]", file.toString(), convert));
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
