package com.ifacebox.web.modules.transaction.bulletin.utils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileUtil {

    public static boolean delFile(String filePath){
        try {
            File file = new File(filePath);
            if(file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public  static Boolean createFolder(String mkdirName) {
        try {
            File dirFile = new File(mkdirName);// mkdirName为传建文件夹路径
            boolean bFile = dirFile.exists();
            // 文件夹存在直接返回
            if (bFile == true) {
                return true;
            } else {
                bFile = dirFile.mkdirs();
                if (bFile == true) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean fileCreate(String content, String filePath, String fileName) {
        File file = new File(filePath);
        file.mkdirs();
        FileWriter fwriter = null;
        try {
            fwriter = new FileWriter(filePath + "/" +  fileName);
            fwriter.write(content);
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        } finally {
            try {
                fwriter.flush();
                fwriter.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        return true;
    }
}
