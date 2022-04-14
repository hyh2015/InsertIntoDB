package com.s1.utils;

import java.util.ArrayList;
import java.util.List;

public class TimeRecord {

    private List<Long> fileRecord = new ArrayList<>();

    public List<Long> getFileRecord() {
        return fileRecord;
    }

    public long getCountTime() {
        long count = 0L;
        if (fileRecord.isEmpty()) {
            return count;
        }

        for (Long time : fileRecord) {
            count += time;
        }

        return count;
    }

    private TimeRecord() {
    }

    public static TimeRecord getInstance() {
        return TimeRecordInstance.instance;
    }

    private static class TimeRecordInstance {
        private static TimeRecord instance = new TimeRecord();
    }


}
