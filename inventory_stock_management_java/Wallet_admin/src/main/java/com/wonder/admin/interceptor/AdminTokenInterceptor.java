package com.wonder.admin.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.wonder.common.common.AjaxResult;
import com.wonder.framework.authorization.CheckAdminToken;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;



public class AdminTokenInterceptor implements HandlerInterceptor {

    @Autowired
    CheckAdminToken checkAdminToken;

    //程序处理之前需要处理的业务
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    	//跨域
        String method = request.getMethod();
        if(method.equalsIgnoreCase("OPTIONS")){
            return true;
        }
    	
    	response.setCharacterEncoding("UTF-8");
        String token = checkAdminToken.getTokenFormRequest(request);

        if(token == null || token.isEmpty()){
            response.getWriter().write(JSONObject.toJSONString(AjaxResult.unauthorized()));
            return false;
        }

        Boolean result = checkAdminToken.check(token);
        if(!result){
            response.getWriter().write(JSONObject.toJSONString(AjaxResult.unauthorized()));
            return false;
        }
        return true;
    }


    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response, Object handler, ModelAndView modelAndView) {
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response, Object handler, Exception ex) {

    }

}
