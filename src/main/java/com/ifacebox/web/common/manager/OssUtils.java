package com.ifacebox.web.common.manager;
import ch.qos.logback.core.net.SyslogOutputStream;
import com.aliyun.oss.OSSClient;
import com.ifacebox.web.common.config.OssConfig;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
@Component
public class OssUtils {
    @Resource
    public OssConfig confog;
    //上传文件
    public boolean uploadFile(String ossList, String fileName, File file){
        OSSClient ossClient = null;
        try {
            ossClient = new OSSClient(confog.getEndpoint(), confog.getAccessKeyId(), confog.getAccessKeySecret());
            // 上传文件。
            ossClient.putObject(ossList,fileName,file);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }finally{
            // 关闭Client。
            if(ossClient!=null){
                ossClient.shutdown();
            }
        }
        return true;
    }

    //创建文件夹
    public boolean createFolder(String ossList,String dir){
        OSSClient ossClient = null;
        try {
            ossClient = new OSSClient(confog.getEndpoint(), confog.getAccessKeyId(), confog.getAccessKeySecret());
            ossClient.putObject(ossList,dir, new ByteArrayInputStream(new byte[0]));
            // 关闭Client。
            ossClient.shutdown();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }finally{
            // 关闭Client。
            if(ossClient!=null){
                ossClient.shutdown();
            }
        }
        return true;
    }
}
