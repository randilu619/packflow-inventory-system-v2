package com.wonder.admin.domain.vo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

/**
 * 
 * @author luzhongren
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KeyValuePair implements Serializable{
	
	 /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
     * 键
     */
    private String key;

    /**
     * 值
     */
    private Object val;

    /**
     * 树状结构父节点
     */
    
    private Long pid;

}
