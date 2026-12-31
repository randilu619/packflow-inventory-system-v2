package com.wonder.common.exception;


public enum ExceptionCodeEnum implements ExceptionHandler{
    // 数据操作错误定义
    SUCCESS(200, "操作成功","system.success"),
    FAILED(501, "操作失败", "system.fail"),
    PRAM_NOT_MATCH(400, "参数不正确", "system.system.parameterError"),
    VALIDATE_FAILED(400, "参数检验失败", "system.validateFailed"),
    UNAUTHORIZED(401, "未登录或token过期，请登录！","system.unauthorized"),
    FORBIDDEN(403, "没有相关权限", "system.forbidden"),
    NOT_FOUND(404, "没有找到相关数据", "system.notFound"),
    ERROR(500, "系统异常", "system.exception"),
    ;

    private long code;
    private String message;
    private String msgId;

    private ExceptionCodeEnum(long code, String message){
        this.code = code;
        this.message = message;
    }
    private ExceptionCodeEnum(long code, String message,String msgId){
        this.code = code;
        this.message = message;
        this.msgId = msgId;
    }

    @Override
    public long getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
    @Override
	public String getMsgId() {
		return msgId;
	}

}
