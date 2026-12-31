package com.wonder.api.framework.authorization;


import com.wonder.common.constants.Constants;
import com.wonder.common.exception.XhadminException;
import com.wonder.common.utils.ThreadLocalUtil;
import com.wonder.framework.authorization.TokenUserManager;
import com.wonder.framework.authorization.TokenUserModel;
import com.wonder.framework.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 检测token是否过期
 * Created on 2019/11/23
 * @author wonder
 */
@Component
public class CheckFrontToken {

    @Autowired
    protected RedisCache redisCache;
    
    
    @Autowired
    protected TokenUserManager tokenManager;


    public Boolean check(String token) {

        try {
            boolean exists = redisCache.exists(Constants.CLIENT_TOKEN_KEY + token);
            if (exists) {
                Object value = redisCache.get(Constants.CLIENT_TOKEN_KEY + token);

                Map<String, Object> hashedMap = new HashMap<>();
                hashedMap.put("uid", value);
                ThreadLocalUtil.set(hashedMap);

                redisCache.set(Constants.CLIENT_TOKEN_KEY + token, value, Constants.TOKEN_EXPRESS_MINUTES, TimeUnit.MINUTES);
//            }else{
//                //判断路由，部分路由不管用户是否登录/token过期都可以访问
//                exists = checkRouter(ServletUtils.getUri(request));
//            }

            }
            return exists;
        } catch (Exception e) {
            return false;
        }

    }
//   
//    //路由在此处，则返回true，无论用户是否登录都可以访问
//    public boolean checkRouter(String uri) {
//        String[] routerList = {
//                "api/front/login",
//                "api/front/home",
//                "api/front/index",
//                "api/front/register",
//                "api/front/sms",
//        };
//
//        return ArrayUtils.contains(routerList, uri);
//    }

    public String getTokenFormRequest(HttpServletRequest request){
    	 String pathToken =request.getParameter(Constants.HEADER_AUTHORIZATION_KEY);
         if(null != pathToken){
             return pathToken;
         }
        return request.getHeader(Constants.HEADER_AUTHORIZATION_KEY);
    }
    
 public Long getUserIdByToken(HttpServletRequest request) {
    	
		String token=getTokenFormRequest(request);
		Boolean tokenExsit = tokenManager.checkToken(token, Constants.CLIENT_TOKEN_KEY);
        if(!tokenExsit){
            throw new XhadminException("user.token.not.effect");
        }
        return tokenManager.getToken(token, Constants.CLIENT_TOKEN_KEY);
	}
}