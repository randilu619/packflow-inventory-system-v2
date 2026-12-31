package com.wonder.admin.domain.vo;

import lombok.Data;

/**
 * 用户登录对象
 * 
 * @author 
 */
@Data
public class LoginBody {
	 /**
     * 用户名
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 验证码
     */
    private String verify;

    /**
     * 唯一标识
     */
    private String key = "";
    
    /**
     * Google 密钥，备用
     */
    private String googleSecret="";

}

