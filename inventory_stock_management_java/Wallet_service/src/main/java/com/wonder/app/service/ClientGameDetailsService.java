///**
// * @filename:ClientGameDetailsService Jul 17, 2023
// * @project Wonder Vue Admin Api  1.1.0
// * Copyright(c) 2022 Wonder Co. Ltd.
// * All right reserved.
// */
//package com.wonder.app.service;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.baomidou.mybatisplus.extension.service.IService;
//
///**
// * @Description:TODO(客戶端遊戲詳情服务层)
// * @version: 1.1.0
// * @author: Wonder
// *
// */
//public interface ClientGameDetailsService extends IService<ClientGameDetails> {
//
//
//    /**
//     * 验证客戶端遊戲詳情信息
//     *
//     * @param clientGameDetails
//     * @param type
//     * @return 结果
//     */
//    public String validate(ClientGameDetails clientGameDetails,String type);
//
//
//	 /**
//	 * Description:客戶端遊戲詳情分页返回
//	 * @param request//检索条件
//	 * @param page//分页参数
//	 * @return IPage<ClientGameDetails>   //分页记录
//	 */
//    public IPage<ClientGameDetails> selectList(ClientGameDetailsRequest request, Page<ClientGameDetails> page);
//
//
//}
