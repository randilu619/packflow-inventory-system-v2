package com.wonder.framework.authorization;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import com.wonder.common.common.AjaxResult;
import com.wonder.common.constants.Constants;
import com.wonder.common.exception.XhadminException;
import com.wonder.framework.redis.RedisCache;
import com.wonder.common.utils.ThreadLocalUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Component
public class TokenAdminManagerImpl implements TokenAdminManager {

    @Autowired
    private HttpServletRequest request;

    @Autowired
    protected RedisCache redisUtil;



    /**
     * 生成Token
     * @param account String 账号
     * @param value String 存储value
     * @param modelName String 模块
     * @author Mr.Zhang
     * @since 2020-04-29
     */
    @Override
    public TokenAdminModel createToken(String account, String value, String modelName) throws Exception {
        String _token = UUID.randomUUID().toString().replace("-", "");
        TokenAdminModel token = new TokenAdminModel(account, _token);
        token.setUserNo(account);
        String clientType = request.getParameter("clienttype");
        token.setClienttype(clientType == null ? "Web" : clientType);
        token.setHost(request.getRemoteHost());
        token.setLastAccessedTime(System.currentTimeMillis());

        redisUtil.set(modelName + _token, value,
                Constants.TOKEN_EXPRESS_MINUTES, TimeUnit.MINUTES);

        Map<String, Object> hashedMap = new HashMap<>();
        hashedMap.put(modelName, value);
        ThreadLocalUtil.set(hashedMap);
       // redisUtil.set(Constants.HEADER_AUTHORIZATION_KEY,token.getToken());
        return token;
    }

    /**
     * 获取本地存储的实际
     * @param key String 模块
     */
    @Override
    public String getLocalInfoException(String key) {
        Object value = ThreadLocalUtil.get(key);
        if(value == null){
            throw new XhadminException("user.token.expired");
        }
        return value.toString();
    }

    /**
     * 获取本地存储的实际
     * @param key String 模块
     */
    @Override
    public Object getLocalInfo(String key) {
        if(StringUtils.isNotBlank(key)){
            return ThreadLocalUtil.get(key);
        }
        return null;
    }

    /**
     * 获取用户id
     */
    @Override
    public Integer getLocalUserId() {
        return Integer.parseInt(getLocalInfoException("id"));
    }

    /**
     * 检测Token
     * @param token String token
     * @param modelName String 模块
     */
    @Override
    public boolean checkToken(String token, String modelName) {
        return redisUtil.exists(modelName + token);
    }

    /**
     * 检测Token
     * @param token String token
     * @param modelName String 模块
     */
    @Override
    public Long getToken(String token, String modelName) {
         Object o = redisUtil.get(modelName + token);
         if(o==null) return null;
//            TokenModel tokenModel = new TokenModel();
//            tokenModel.setUserNo(o.toString());
           // tokenModel.setUserId(Integer.parseInt(o.toString()));
        return Long.parseLong(o.toString());
    }


    @Override
    public String getCurrentClienttype(String userno) {
        return null;
    }

    /**
     * 删除Token
     * @param token String token
     * @param modelName String 模块
     */
    @Override
    public void deleteToken(String token, String modelName) {
        redisUtil.remove(modelName +token);
    }

    @Override
    public Integer getUserCount() {
        return null;
    }

    @Override
    public AjaxResult<TokenAdminModel> getOnlineUsers(Integer pageNo, Integer pageSize) {
        return null;
    }

    @Override
    public TokenAdminModel getRealToken(String userno) {
        return null;
    }

}
