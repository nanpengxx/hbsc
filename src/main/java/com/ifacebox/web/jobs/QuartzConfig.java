package com.ifacebox.web.jobs;

import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {

    /**
     * 广告展现job
     */
    @Bean
    public JobDetail noticeDetail() {
        return JobBuilder.newJob(NoticeJob.class).withIdentity("回调数据入库").storeDurably().build();
    }
    @Bean
    public Trigger noticeQuartzTrigger() {
        return TriggerBuilder.newTrigger().forJob(noticeDetail())
                .withIdentity("回调数据入库")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 0 * * ?"))
                .build();
    }

    /**
     * 订单日消耗Job
     *
     *
     */
    @Bean
    public JobDetail consumeDetail() {
        return JobBuilder.newJob(ConsumeJob.class).withIdentity("订单日消耗统计/入库").storeDurably().build();
    }

    @Bean
    public Trigger consumeQuartzTrigger() {
        return TriggerBuilder.newTrigger().forJob(consumeDetail())
                .withIdentity("订单日消耗统计/入库")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 2 * * ?"))
                .build();
    }

    /**
     * 系统监播生成Job
     *
     *
     */
    @Bean
    public JobDetail SysNoticeDetail() {
        return JobBuilder.newJob(SystemNoticeJob.class).withIdentity("系统订单监播数据/入库").storeDurably().build();
    }

    @Bean
    public Trigger SysNoticeQuartzTrigger() {
        return TriggerBuilder.newTrigger().forJob(SysNoticeDetail())
                .withIdentity("系统订单监播数据/入库")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 1 * * ?"))
                .build();
    }
}
