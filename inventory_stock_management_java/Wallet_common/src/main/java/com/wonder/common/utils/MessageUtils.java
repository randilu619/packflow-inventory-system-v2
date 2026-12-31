package com.wonder.common.utils;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import com.wonder.common.utils.spring.SpringUtils;


/**
 * 获取i18n资源文件
 * 
 * @author 
 */
public class MessageUtils
{
    /**
     * 根据消息键和参数 获取消息 委托给spring messageSource
     *
     * @param code 消息键
     * @param args 参数
     * @return 获取国际化翻译值
     */
    public static String message(String code, Object... args)
    {
        MessageSource messageSource = SpringUtils.getBean(MessageSource.class);
        try {
        	 String local_message=messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
             return local_message;
		} catch (Exception e) {
			// TODO: handle exception
			return code;
		}
       
    }
}