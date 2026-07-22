package com.ifacebox.web.jobs;

import com.ifacebox.web.common.manager.JedisManager;
import com.ifacebox.web.media.utils.CoreUtils;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.order.service.OrderMonitorService;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class SystemNoticeJob extends BaseJob{
    @Resource
    public OrderInfoService orderInfoService;

    @Resource
    public OrderMonitorService orderMonitorService;

    @Resource
    public JedisManager jedisManager;

    public static String baseKey = "lock_Sys_Notice_";

    @Override
    public void executeJob(JobExecutionContext jobExecutionContext) throws Exception {
        String time = BaseUtils.dateFormat(BaseUtils.yesterDate(),"yyyy-MM-dd");
        //查找昨天正在完成的订单
        List<OrderInfo> list = orderInfoService.findPlayOrder(time);
        String lockKey = null;
        System.out.println(list.size());
        for(OrderInfo order:list){
            try{
                lockKey = baseKey+order.getOrderId()+"_"+time;
                System.out.println(lockKey);
                if(jedisManager.tryGetDistributedLock(CoreUtils.ORDER_NOTICE_DB_INDEX_LOCK,lockKey,lockKey,60*60*23)){
                    System.out.println("开始执行!");
                    orderMonitorService.SysNoticeInsert(order.getOrderId(),time);
                }
            }catch (Exception e){
                e.printStackTrace();
                continue;
            }
        }
    }
}
