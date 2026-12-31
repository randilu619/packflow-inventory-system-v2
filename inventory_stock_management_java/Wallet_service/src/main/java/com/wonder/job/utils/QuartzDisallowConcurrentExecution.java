package com.wonder.job.utils;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;

import com.wonder.admin.domain.Job;


/**
 * 定时任务处理（禁止并发执行）
 * 
 * @author numberone
 *
 */
@DisallowConcurrentExecution
public class QuartzDisallowConcurrentExecution extends AbstractQuartzJob
{
    @Override
    protected void doExecute(JobExecutionContext context, Job job) throws Exception
    {
        JobInvokeUtil.invokeMethod(job);
    }
}
