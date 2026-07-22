package com.ifacebox.web.modules.resource.utils;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

public class BaseUtils {

    /**
     * 将指定的日期字符串转换成日期
     * @param dateStr 日期字符串
     * @param pattern 格式
     * @return 日期对象
     */
    public static Date parseDate(String dateStr, String pattern)
    {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        Date date;
        try {
            date = sdf.parse(dateStr);
        } catch (ParseException e) {
            throw  new RuntimeException("日期转化错误");
        }
        return date;
    }

    /**
     * 时间转String
     * @return
     * @throws ParseException
     */
    public static String dateFormat(Date date, String format) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat();
        simpleDateFormat.applyPattern(format);
        return simpleDateFormat.format(date);
    }

    public static Date yesterDate() {
        return new Date(System.currentTimeMillis() - 1000 * 60 * 60 * 24);
    }

    public static String getProgress(int success,int total){
        double result = (double)success/total;
        return String.format("%.2f", result*100)+"%";
    };

    public static String getUUID() {
        UUID uuid = UUID.randomUUID();
        String str = uuid.toString();
        return str.replace("-", "");
    }

    public static String getUUID(int num) {
        String[] chars = new String[]{"a", "b", "c", "d", "e", "f",
                "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s",
                "t", "u", "v", "w", "x", "y", "z", "0", "1", "2", "3", "4", "5",
                "6", "7", "8", "9", "A", "B", "C", "D", "E", "F", "G", "H", "I",
                "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V",
                "W", "X", "Y", "Z"};
        StringBuilder shortBuffer = new StringBuilder();
        String uuid = java.util.UUID.randomUUID().toString().replace("-", "");
        for (int i = 0; i < num; i++) {
            String str = uuid.substring(i * 4, i * 4 + 4);
            int x = Integer.parseInt(str, 16);
            shortBuffer.append(chars[x % 0x3E]);
        }
        return shortBuffer.toString();
    }

    // 返回文件路径
    public static String getFolder() {
        String year = getYear() + "/";
        String month = getMonth() < 10 ? "0" + getMonth() + "/" : getMonth() + "/";
        String day = getDay() < 10 ? "0" + getDay() + "/" : getDay() + "/";
        return year + month + day;
    }

    /**
     * 创建文件夹
     * @param mkdirName 文件夹路径
     * @return 是否创建成功
     */
    public synchronized static Boolean createFolder(String mkdirName) {
        try {
            File dirFile = new File(mkdirName);// mkdirName为传建文件夹路径
            boolean bFile = dirFile.exists();
            // 文件夹存在直接返回
            if (bFile) {
                return true;
            } else {
                bFile = dirFile.mkdirs();
                return bFile;
            }
        } catch (Exception e) {
            return false;
        }
    }
    /**
     * 年
     *
     * @return 年
     */
    public static int getYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    /**
     * 月
     *
     * @return 月
     */
    public static int getMonth() {
        return Calendar.getInstance().get(Calendar.MONTH) + 1;
    }
    /**
     * 日
     *
     * @return 日
     */
    public static int getDay() {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    }


    public static String getFileMd5(File file) {
            if (!file.isFile()) {
                return null;
            }
            MessageDigest digest;
            FileInputStream in;
            byte[] buffer = new byte[1024];
            int len;
            try {
                digest = MessageDigest.getInstance("MD5");
                in = new FileInputStream(file);
                while ((len = in.read(buffer, 0, 1024)) != -1) {
                    digest.update(buffer, 0, len);
                }
                in.close();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
            return bytesToHexString(digest.digest());
    }
    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder();
        if (src == null || src.length <= 0) {
            return null;
        }
        for (byte b : src) {
            int v = b & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }
}
