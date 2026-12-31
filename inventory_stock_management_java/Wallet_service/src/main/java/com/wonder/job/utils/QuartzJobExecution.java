package com.wonder.job.utils;

import org.quartz.JobExecutionContext;

import com.wonder.admin.domain.Job;

/**
 * 定时任务处理（允许并发执行）
 * 
 * @author numberone
 *
 */
public class QuartzJobExecution extends AbstractQuartzJob
{
    @Override
    protected void doExecute(JobExecutionContext context, Job job) throws Exception
    {
        JobInvokeUtil.invokeMethod(job);
    }
}
