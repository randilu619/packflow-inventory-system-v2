/**
 * @filename:SysRoleService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysRole;
import com.wonder.admin.request.SysRoleRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(分组权限管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysRoleService extends IService<SysRole> {

 /**
     * 修改分组权限管理信息
     * 
     * @param SysRole信息
     * @return 结果
     */
    public int updateEx(SysRole sysRole);
    
    
     /**
	 * Description:分组权限管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysRole> selectList(SysRoleRequest request, Page<SysRole> page);
	
}