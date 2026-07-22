package com.ifacebox.web.jobs;

import com.ifacebox.web.common.manager.JedisManager;
import com.ifacebox.web.media.service.MediaOrderService;
import com.ifacebox.web.media.utils.CoreUtils;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.quartz.*;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.ScanParams;
import redis.clients.jedis.ScanResult;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Component
public class NoticeJob extends BaseJob {
    @Resource
    public MediaOrderService MediaOrderService;
    @Resource
    public JedisManager jedisManager;

    @Override
    public void executeJob(JobExecutionContext jobExecutionContext) throws Exception {
        String nowTime = BaseUtils.dateFormat(new Date(),"yyyy-MM-dd");
        Set<String> set = jedisManager.getAllKey(CoreUtils.ORDER_NOTICE_DB_INDEX);
        Jedis jedis = jedisManager.getJedis(CoreUtils.ORDER_NOTICE_DB_INDEX);
        // 游标初始值为0
        String cursor = ScanParams.SCAN_POINTER_START;
        String tempKey = "*";
        ScanParams scanParams = new ScanParams();
        scanParams.match(tempKey);// 匹配Key
        scanParams.count(1000);
        String lockKey;
        while (true){
            //使用scan命令获取数据，使用cursor游标记录位置，下次循环使用
            ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
            cursor = scanResult.getCursor();// 返回0 说明遍历完成
            List<String> list = scanResult.getResult();
            for(String key:list){
                lockKey = key;
                try{
                    if(jedisManager.tryGetDistributedLock(CoreUtils.ORDER_NOTICE_DB_INDEX_LOCK,key,key,60*60*23)){
                        String args [] = key.split(CoreUtils.CONNECT_FLAG);
                        if(args.length!=4){
                            continue;
                        }
                        if (!nowTime.equals(getTime(args))&&MediaOrderService.updateNotice(args,Integer.parseInt(jedisManager.getValue(key,CoreUtils.ORDER_NOTICE_DB_INDEX)))){
                            jedisManager.delKey(key,CoreUtils.ORDER_NOTICE_DB_INDEX);
                        }
                    }
                }catch (Exception e){
                    e.printStackTrace();
                    continue;
                }
/*                finally {
                    jedisManager.releaseDistributedLock(CoreUtils.ORDER_NOTICE_DB_INDEX_LOCK,lockKey,lockKey);
                }*/
            }
            if ("0".equals(cursor)){
                break;
            }
        }
        jedisManager.close(jedis);
    }
    public String getOrderId(String args []){
        return args[0];
    }
    public String getPoiId(String args []){
        return args[1];
    }
    public String getAdType(String args []){
        return args[2];
    }
    public String getTime(String args []){
        return args[3];
    }
}