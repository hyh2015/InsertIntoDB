package com.s1.l2o;

import com.google.common.collect.Lists;
import com.s1.l2hg.L2HG;
import com.s1.l2hg.L2HGByCopy;
import com.s1.l2hm.L2HM;
import com.s1.l2kb.L2KingBaseByCopy;
import com.s1.l2pg.L2PGByCopy;
import com.s1.l2vd.L2VD;
import com.s1.l2vd.L2VDByCopy;
import com.s1.utils.L2OConfig;
import com.s1.utils.PropertiesUtil;
import com.s1.utils.TimeRecord;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.filefilter.DirectoryFileFilter;
import org.apache.commons.io.filefilter.FileFilterUtils;
import org.apache.commons.io.filefilter.SuffixFileFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class L2OServer {
    private static final Logger LOG = LoggerFactory.getLogger(L2OServer.class);

    int fileNum = Integer.parseInt(PropertiesUtil.FILE_NUM);
    int threadNum = Integer.parseInt(PropertiesUtil.THREAD_NUM);
    String path = PropertiesUtil.LOCALFILE_PATH;

    public void startUp() throws SQLException {
//        L2OConfig config = new ConfigUtil().getL2OConfig();
        File file = new File(path);
        long start = System.currentTimeMillis();
        ExecutorService executorService = Executors.newFixedThreadPool(threadNum);
        if (file.isFile()) {
            startRun(executorService, file);
//            startRun(executorService, file, config);
        } else if (file.isDirectory()) {
            File[] allFiles = file.listFiles();

            ArrayList<File> files = new ArrayList<>();
            for (File matchFile : allFiles) {
                if (matchFile.isFile() && matchFile.getName().startsWith(PropertiesUtil.FILE_PREFIX)) {
                    files.add(matchFile);
                }

            }

            if (files.size() > fileNum) {
                for (int i = 0; i < fileNum; i++) {
                    startRun(executorService, files.get(i));
                }

            } else {
                for (File matchFile : files) {

                    if (matchFile.isFile()) {

                        startRun(executorService, matchFile);

                    }
                }
            }
        }

        executorService.shutdown();
        boolean isFinish = false;
        while (!isFinish) {
            if (executorService.isTerminated()) {
                isFinish = true;
                long end = System.currentTimeMillis();
                double time = (end - start) / 1000.0;
                LOG.info("FINISHED!!!");
                int fileNum = TimeRecord.getInstance().getFileRecord().size();
                long countTime = TimeRecord.getInstance().getCountTime();
                long convert = TimeUnit.SECONDS.convert(countTime, TimeUnit.MILLISECONDS);
                LOG.info(String.format("insert [%s]files cost [%s]seconds, avgTime [%s]seconds", fileNum, convert, convert / (fileNum + 0.0)));
                LOG.info(String.format("cost time include transforTime is [%s] seconds", time));
            }
        }
    }

    private void startRun(ExecutorService executorService, File file) {

        if (PropertiesUtil.IS_BULK_LOAD) {
            if ("highgo".equalsIgnoreCase(PropertiesUtil.DB_TYPE)) {
                LOG.info("Insert by HIGHGO_COPY!");
                executorService.execute(() -> {
                    new L2HGByCopy().startWriteWithVastDataCopyIn(file);
//                    new L2HG().startWriteWithHighgoBulkload(file);
                });
            } else if ("vastdata".equalsIgnoreCase(PropertiesUtil.DB_TYPE)) {
                LOG.info("Insert by VASTDATA_COPY!");
                executorService.execute(() -> {
                    new L2VDByCopy().startWriteWithVastDataCopyIn(file);
//                    new L2VD().startWriteWithVastDataBulkload(file);
                });
            } else if ("pgdb".equalsIgnoreCase(PropertiesUtil.DB_TYPE) || "ivory".equalsIgnoreCase(PropertiesUtil.DB_TYPE)) {
                LOG.info("Insert by "+PropertiesUtil.DB_TYPE.toUpperCase()+"_COPY!");
                executorService.execute(() -> {
                    new L2PGByCopy().startWriteWithVastDataCopyIn(file);
                });
            } else if ("kingbase".equalsIgnoreCase(PropertiesUtil.DB_TYPE) || "ivory".equalsIgnoreCase(PropertiesUtil.DB_TYPE)) {
                LOG.info("Insert by KINGBASE_COPY!");
                executorService.execute(() -> {
                    new L2KingBaseByCopy().startWriteWithVastDataCopyIn(file);
                });
            }

        } else {
            executorService.execute(() -> {
                new L2HM().readLocalFile(file);
            });
        }


    }

    private void startRun(ExecutorService executorService, File file, L2OConfig config) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                new L2O().readLocalFile(file, config);
            }
        });
    }

    public static L2OServer getInstance() {
        return L2OServerInstance.instance;
    }

    private static class L2OServerInstance {
        private static L2OServer instance = new L2OServer();
    }

    private L2OServer() {
    }
}
