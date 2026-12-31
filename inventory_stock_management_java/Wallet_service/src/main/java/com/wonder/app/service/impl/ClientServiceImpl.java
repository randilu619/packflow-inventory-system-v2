/**
 * @filename:ClientServiceImpl Jul 14, 2023
 * @project Wonder Vue Admin Api  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 *//*

package com.wonder.app.service.impl;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

*/
/**
 * @Description:TODO(客户服务实现)
 *
 * @version: 1.1.0
 * @author: Wonder
 * 
 *//*

@Service
public class ClientServiceImpl  extends ServiceImpl<ClientDao, Client> implements ClientService  {

    */
/**
     * 验证客户信息
     * 
     * @param client
     * @param type
     * @return String
     *//*

    @Override
    public String validate(Client client,String type){
    
    
       return "";
    }
    
    
    */
/**
	 * Description:客户分页返回
	 * @param request //检索条件
	 * @param page //分页参数
	 * @return IPage<Client>   //分页记录
	 *//*

	@Override 
	public IPage<Client> selectList(ClientRequest request, Page<Client> page){
	    LambdaQueryWrapper<Client> lambdaQueryWrapper = new LambdaQueryWrapper<>();
	    
	    if (null != request.getId()) {
	       lambdaQueryWrapper.eq(Client::getId, request.getId());
	      }               
             
        
		lambdaQueryWrapper.orderByDesc(Client::getId);	
		Page<Client> selectPage = this.baseMapper.selectPage(page, lambdaQueryWrapper);
		return selectPage;
    }

	@Override
	public Client findByApikey(String apikey) {
		LambdaQueryWrapper<Client> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.eq(Client::getApi_key,apikey);
		return this.baseMapper.selectOne(lambdaQueryWrapper);
	}


}*/
