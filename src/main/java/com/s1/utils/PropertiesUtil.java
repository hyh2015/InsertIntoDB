package com.s1.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * 读取配置信息获取相关信息
 */
public class PropertiesUtil {
    private static final Logger LOG = LoggerFactory.getLogger(PropertiesUtil.class);
    private static Properties prop;

    public static  String DB_USER;
    public static  String DB_PASSWORD;
    public static  String DB_URL;
    public static  String DB_DRIVER;
    public static  String LOCALFILE_PATH;
    public static  String TABLE_NAME;
    public static  String FILE_NUM;
    public static  String THREAD_NUM;
    public static  String COMMIT_SIZE;
    public static  String FILE_PREFIX;
    public static  boolean IS_BULK_LOAD;
    public static  String DB_TYPE;

    public static final String PARSE_BADFILE = "./parse_badfile/";
    public static final String DUPLICATE_BADFILE = "./duplicate_badfile/";

    static {
        prop = new Properties();
        try {
            File file = getLocation("l2o.properties", Paths.get("./"));
            FileInputStream fis = new FileInputStream(file.getAbsolutePath());
            prop.load(fis);
            DB_USER = getProperty("db.user");//用户名
            DB_PASSWORD = getProperty("db.password");//密码
            DB_URL = getProperty("db.url");//jdbcurl
            DB_DRIVER = getProperty("db.driver");//jdbcurl
            LOCALFILE_PATH = getProperty("localfile.path");//入库文件路径
            TABLE_NAME = getProperty("table.name").toUpperCase();//入库表名
            FILE_NUM = getProperty("file.num", -1);//要入的文件数
            THREAD_NUM = getProperty("thread.num", 5);//开启的线程数
            COMMIT_SIZE = getProperty("commit.size", 100000);//commit size
            FILE_PREFIX = getProperty("file.prefix", "");//文件前缀
            IS_BULK_LOAD = getProperty("db.bulkload", false);
            DB_TYPE = getProperty("db.type", "rdbms");

        } catch (Exception e) {
            LOG.info(e.toString());
        }
    }

    public static File getLocation(String name, Path path) {
        File file = null;
        if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            LOG.info(String.format("[%s]:::does not exist!"));
        }

        try {
            path = path.toAbsolutePath().toRealPath();
            file = new File(path + File.separator + name);
        } catch (IOException e) {
            LOG.info(String.format("[%s]:::not accessable!", name));
        }

        LOG.info(String.format("read properties file : [%s]", file.getAbsolutePath()));
        return file;
    }

    public static String getProperty(String key) {
        if (key == null || key.isEmpty()) {
            return "";
        }

        return prop.getProperty(key);
    }

    public static String getProperty(String key, int num) {
        String property = getProperty(key);
        if (property == null || property.isEmpty()) {
            return Integer.toString(num);
        }
        return property;
    }

    public static String getProperty(String key, String def) {
        String property = getProperty(key);
        if (property == null || property.isEmpty()) {
            return def;
        }
        return property;
    }

    public static boolean getProperty(String key, boolean def) {
        String property = getProperty(key);
        if (property == null || property.isEmpty()) {
            return def;
        }

        return "true".equalsIgnoreCase(property);
    }
}
