/**
 * @filename:NoticeService 2022-2-24
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.Notice;
import com.wonder.admin.request.NoticeRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(内部通知服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface NoticeService extends IService<Notice> {

    
    /**
     * 验证内部通知信息
     * 
     * @param Notice信息
     * @return 结果
     */
    public String validate(Notice notice);
    
	 /**
	 * Description:内部通知分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<Notice> selectList(NoticeRequest request, Page<Notice> page);
    
	
}