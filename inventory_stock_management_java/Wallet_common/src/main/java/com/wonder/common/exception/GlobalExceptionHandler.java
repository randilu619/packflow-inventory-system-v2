package com.wonder.common.exception;

import java.util.Objects;

import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.wonder.common.common.AjaxResult;

import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;



@RestControllerAdvice
public class GlobalExceptionHandler {
	
	 /**
     * 拦截表单参数校验
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler({BindException.class})
    public AjaxResult<?> bindException(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        return AjaxResult.failed(ExceptionCodeEnum.VALIDATE_FAILED, Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage());
    }

    /**
     * 拦截JSON参数校验
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public AjaxResult<?> bindException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        return AjaxResult.failed(ExceptionCodeEnum.VALIDATE_FAILED,Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage());
    }

    /**
     * 拦截参数类型不正确
     * @param e
     * @return
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public AjaxResult<?> bindException(HttpMediaTypeNotSupportedException e){
        return AjaxResult.failed(ExceptionCodeEnum.PRAM_NOT_MATCH,Objects.requireNonNull(e.getMessage()));
    }


    //声明要捕获的异常
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public <T> AjaxResult<?> defaultExceptionHandler(Exception e) {
        e.printStackTrace();
        if(e instanceof XhadminException) {
        	//logger.error(e.getMessage());
            return AjaxResult.failed(ExceptionCodeEnum.FAILED,Objects.requireNonNull(e.getMessage()));
        }
        if(e instanceof TokenException) {
        	//logger.error(e.getMessage());
            return AjaxResult.failed(ExceptionCodeEnum.UNAUTHORIZED,Objects.requireNonNull(e.getMessage()));
        }
        if(e instanceof MissingServletRequestParameterException){
            return AjaxResult.failed(ExceptionCodeEnum.PRAM_NOT_MATCH, Objects.requireNonNull(e.getMessage()));
        }
        //未知错误
        return AjaxResult.failed(ExceptionCodeEnum.ERROR,e.getMessage());
    }

}
