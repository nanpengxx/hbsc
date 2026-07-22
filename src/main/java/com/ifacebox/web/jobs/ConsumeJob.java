package com.ifacebox.web.jobs;

import com.ifacebox.web.common.manager.JedisManager;
import com.ifacebox.web.media.utils.CoreUtils;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class ConsumeJob extends BaseJob{
    @Resource
    public OrderInfoService OrderInfoService;
    @Resource
    public JedisManager jedisManager;

    public static String baseKey = "lock_consume_";

    @Override
    public void executeJob(JobExecutionContext jobExecutionContext) {
        doConsume();
    }

    public void doConsume(){
        String time = BaseUtils.dateFormat(BaseUtils.yesterDate(),"yyyy-MM-dd");
        //查找昨天正在完成的订单
        List<OrderInfo> list = OrderInfoService.findPlayOrder(time);
        String lockKey = null;
        for(OrderInfo order:list){
            try{
                lockKey = baseKey+order.getOrderId()+"_"+time;
                if(jedisManager.tryGetDistributedLock(CoreUtils.ORDER_NOTICE_DB_INDEX_LOCK,lockKey,lockKey,60*60*23)){
                    OrderInfoService.updateConsume(order,time);
                }
            }catch (Exception e){
                e.printStackTrace();
                continue;
            }
/*            finally {
                jedisManager.releaseDistributedLock(CoreUtils.ORDER_NOTICE_DB_INDEX_LOCK,lockKey,lockKey);
            }*/
        }
    }
}
