package com.wonder.common.common;

/**
 * @author 
 * @Description 短信配置
 * @since 2020-04-17
 **/
public class SmsConstants {
    //------------------------------------------------短信配置------------------------------------------------
    //验证码接口
    public static final String SMS_API_CAPTCHA_URI = "sms/captcha";
    //账号注册地址
    public static final String SMS_API_REGISTER_URI = "sms/register";
    //公共短信模板列表
    public static final String SMS_API_PUBLIC_TEMP_URI = "sms/publictemp";
    //公共短信模板添加
    public static final String SMS_API_PUBLIC_TEMP_USE_URI = "sms/use";
    //获取账号信息
    public static final String SMS_API_USER_INFO_URI = "sms/userinfo";
    //支付套餐
    public static final String SMS_API_PAY_TEMP_LIST_URI = "sms/meal";
    //支付二维码
    public static final String SMS_API_PAY_QR_CODE_URI = "sms/mealpay";
    //支付二维码
    public static final String SMS_API_APPLY_TEMP_MESSAGE_URI = "sms/apply";
    //短信模板列表
    public static final String SMS_API_TEMP_LIST_URI = "sms/template";
    // 发送短信
    public static final String SMS_API_SEND_URI = "sms/send";
    // 获取发送状态
    public static final String SMS_API_SEND_STATUS = "sms/status";

    //接口异常错误码
    public static final Integer SMS_ERROR_CODE = 400;

    //短信发送队列key
    public static final String SMS_SEND_KEY = "sms_send_list";
    // 发送短信后状态同步key
    public static final String SMS_SEND_RESULT_KEY = "sms_send_result_list";

    // 短信模版配置开关常量
    public static final String SMS_CONFIG_VERIFICATION_CODE = "verificationCode";// 验证码
    public static final Integer SMS_CONFIG_VERIFICATION_CODE_TEMP_ID = 518076;//

    public static final String SMS_CONFIG_LOWER_ORDER_SWITCH = "lowerOrderSwitch";// 支付成功短信提醒
    public static final Integer SMS_CONFIG_LOWER_ORDER_SWITCH_TEMP_ID = 520268;// 对应的模版id


    //手机验证码redis key
    public static final String SMS_VALIDATE_PHONE = "sms_validate_code_";
    
    
    //手机验证码redis key
    public static final String CODE_VALIDATE_EMAIL = "email_validate_code_";

    //短信类型
    // 短信模版配置开关常量
    public static final int SMS_CONFIG_TYPE_VERIFICATION_CODE = 1;// 验证码
    public static final int SMS_CONFIG_TYPE_LOWER_ORDER_SWITCH = 2;// 支付成功短信提醒
    public static final int SMS_CONFIG_TYPE_DELIVER_GOODS_SWITCH = 3;// 发货短信提醒
}
