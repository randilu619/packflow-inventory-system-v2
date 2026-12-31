/**
 * @filename:SysFileService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysFile;
import com.wonder.admin.request.SysFileRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(文件管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysFileService extends IService<SysFile> {

 /**
     * 修改文件管理信息
     * 
     * @param SysFile信息
     * @return 结果
     */
    public int updateEx(SysFile sysFile);
    
    
    /**
     * 验证文件管理信息
     * 
     * @param SysFile信息
     * @return 结果
     */
    public String validate(SysFile sysFile);
    
     /**
	 * Description:文件管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysFile> selectList(SysFileRequest request, Page<SysFile> page);
	
}