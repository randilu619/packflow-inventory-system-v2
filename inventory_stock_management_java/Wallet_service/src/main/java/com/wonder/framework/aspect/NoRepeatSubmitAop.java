package com.wonder.framework.aspect;

import com.wonder.common.constants.Constants;
import com.wonder.common.exception.UtilException;
import com.wonder.framework.aspect.annotation.NoRepeatSubmit;
import com.wonder.framework.redis.RedisCache;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class NoRepeatSubmitAop {

    @Autowired
    private RedisCache redisUtils;

    /**
     *     定义切入点
     */
    @Pointcut("@annotation(com.wonder.framework.aspect.annotation.NoRepeatSubmit)")
    public void noRepeat() {}

    /**
     *     前置通知：在连接点之前执行的通知
     * @param point
     * @throws Throwable
     */
    @Before("noRepeat()")
    public void before(JoinPoint point) throws Exception{
        // 接收到请求，记录请求内容
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        Assert.notNull(request, "request can not null");

        // 此处可以用token或者JSessionId
        String token =request.getHeader(Constants.HEADER_AUTHORIZATION_KEY);
        String path = request.getServletPath();
        String key = getKey(token, path);
        String clientId = getClientId();
//        List<Object> lGet = redisUtils.lGet(key, 0, -1);
        // 获取注解
        Object obj = redisUtils.get(key);
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        NoRepeatSubmit annotation = method.getAnnotation(NoRepeatSubmit.class);
        int timeout = annotation.timeout();
        boolean isSuccess = false;
        if (obj == null) {
            isSuccess = redisUtils.setLock(key, clientId, timeout, TimeUnit.SECONDS);
        }
        if (!isSuccess) {
            // 获取锁失败，认为是重复提交的请求
            redisUtils.setLock(key, clientId, timeout, TimeUnit.SECONDS);
            throw new UtilException("system.noRepeatSubmit");
        }

    }

    private String getKey(String token, String path) {
        return token+":" + path;
    }

    private String getClientId() {
        return UUID.randomUUID().toString();
    }
}
