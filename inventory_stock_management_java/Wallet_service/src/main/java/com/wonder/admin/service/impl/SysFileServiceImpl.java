/**
 * @filename:SysFileServiceImpl 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2018 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service.impl;

import com.wonder.admin.domain.SysFile;
import com.wonder.admin.mapper.SysFileDao;
import com.wonder.admin.service.SysFileService;
import com.wonder.admin.request.SysFileRequest;
import com.wonder.common.utils.StringUtils;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;


/**   
 * @Description:TODO(文件管理服务实现)
 *
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Service
public class SysFileServiceImpl  extends ServiceImpl<SysFileDao, SysFile> implements SysFileService  {

   /**
     * 修改文件管理信息
     * 
     * @param SysFile信息
     * @return 结果
     */
    @Override
    public int updateEx(SysFile sysFile){
       if(sysFile!=null)
		     return this.baseMapper.updateById(sysFile);
       return 0;
    }
    
    /**
     * 验证文件管理信息
     * 
     * @param SysFile信息
     * @return 结果
     */
    @Override
    public String validate(SysFile sysFile){
    
    
       return "";
    }
    
    
    /**
	 * Description:文件管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
	@Override 
	public IPage<SysFile> selectList(SysFileRequest request, Page<SysFile> page){
	    LambdaQueryWrapper<SysFile> lambdaQueryWrapper = new LambdaQueryWrapper<>();
	              
        if (StringUtils.isNotBlank(request.getFilepath())) {
			lambdaQueryWrapper.eq(SysFile::getFilepath, request.getFilepath());
		} 
        if (StringUtils.isNotBlank(request.getHash())) {
			lambdaQueryWrapper.eq(SysFile::getHash, request.getHash());
		} 
        
		lambdaQueryWrapper.orderByDesc(SysFile::getId);	
		Page<SysFile> selectPage = this.baseMapper.selectPage(page, lambdaQueryWrapper);

		return selectPage;
    }
    
	
}