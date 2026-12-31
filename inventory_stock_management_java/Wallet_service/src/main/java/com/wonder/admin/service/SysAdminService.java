/**
 * @filename:SysAdminService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysAdmin;
import com.wonder.admin.domain.vo.LoginBody;
import com.wonder.admin.request.SysAdminRequest;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(后台用户管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysAdminService extends IService<SysAdmin> {

	/**
     * 修改后台用户信息
     * 
     * @param Admin信息
     * @return 结果
     */
    public int updateEx(SysAdmin admin);
    
    
     /**
	 * Description:后台用户分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    //public IPage<SysAdmin> selectList(SysAdminRequest request, Page<SysAdmin> page);

    public List<SysAdmin> selectList(SysAdminRequest user,Page<SysAdmin> page);
    /**
     * 登录
     * @param loginBody
     * @return
     * @throws Exception 
     */
	public String login(LoginBody loginBody) throws Exception;


	/**
	 * 登出
	 * @param token
	 * @return
	 * @throws Exception
	 */
	Boolean logout(String token) throws Exception;


	/**
	 * 根据TOKEN获取用户信息
	 * @param token
	 * @return
	 * @throws Exception
	 */
	SysAdmin getAdminByToken(String token) throws Exception;
	
}