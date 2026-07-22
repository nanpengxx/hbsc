package com.ifacebox.web.jobs;

import com.ifacebox.web.admin.logger.service.TraceLoggerService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.text.MessageFormat;

public abstract class BaseJob implements Job {
    protected static final Logger logger = LoggerFactory.getLogger(BaseJob.class);
    @Resource
    private TraceLoggerService traceLoggerService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try {
            try {
                this.executeJob(jobExecutionContext);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } finally {
            traceLoggerService.addTraceLogger("执行定时任务！【{} - {} - {}】"
                    , jobExecutionContext.getFireInstanceId()
                    , jobExecutionContext.getJobDetail().getKey().getName()
                    , MessageFormat.format("参数：运行时间：{1,date,yyyy-MM-dd HH:mm:ss} 本次运行时间：{2,date,yyyy-MM-dd HH:mm:ss} 上次运行时间：{3,date,yyyy-MM-dd HH:mm:ss} 下次运行时间：{4,date,yyyy-MM-dd HH:mm:ss}"
                            , jobExecutionContext.getMergedJobDataMap().getWrappedMap()
                            , jobExecutionContext.getScheduledFireTime()
                            , jobExecutionContext.getFireTime()
                            , jobExecutionContext.getPreviousFireTime()
                            , jobExecutionContext.getNextFireTime()));
        }
    }

    public abstract void executeJob(JobExecutionContext jobExecutionContext) throws Exception;
}