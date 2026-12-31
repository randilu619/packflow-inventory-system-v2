package com.wonder.common.common;

import java.io.Serializable;

import com.wonder.common.constants.Constants;

import lombok.Data;

/**
 * app分页组件
 * @author bianP
 * @version $Id: AppPage.java, v 0.1 2018年06月20日 下午2:31:23 
 */
@Data
public class PageParam  implements Serializable{
	
	private static final long serialVersionUID = -7248374800878487522L;
	/**
     * <p>当前页</p>
     */
    private int pageNum=(int) Constants.DEFAULT_PAGE;
    /**
     * <p>每页记录数</p>
     */
    private int pageSize= (int) Constants.DEFAULT_LIMIT;

    /**
     * <p>分页外的其它参数</p>
     */
   // private T param;
    
}
