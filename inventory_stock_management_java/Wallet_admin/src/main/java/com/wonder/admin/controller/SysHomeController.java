package com.wonder.admin.controller;

import com.wonder.admin.service.SysConfigService;
import com.wonder.common.common.AjaxResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Api(tags = "主页管理")
@RestController
@CrossOrigin
@RequestMapping("/admin/Home")
public class SysHomeController {



	@Autowired
	SysConfigService sysConfigService;


	/**
	 * @explain 获取基本配置信息
	 * @return Boolean
	 * @author LuZhongren
	 * @time 2022年1月27日
	 */
	@PostMapping("/index")
	@ApiOperation(value = "获取基本配置信息", notes = "作者：LuZhongren")
	public AjaxResult<List<Map<String,Object>>> index() {

		List<Map<String,Object>> listData=new ArrayList<>();

//		QueryWrapper<User> wrapper = new QueryWrapper<>();
//		wrapper.eq("status", 1).and(qw -> qw.eq("type", 0).or().eq("type", 3));
//		Long homeData1Val = userService.selectCount(wrapper);
//		Map<String, Object> homeData1 = new HashMap<>();
//		homeData1.put("name","total number of users");
//		homeData1.put("title","field.Home_total_number_of_users");
//		homeData1.put("value",homeData1Val);
//		listData.add(homeData1);
//
//		QueryWrapper<User> wrapper2 = new QueryWrapper<>();
//		wrapper2.eq("status", 0).and(qw -> qw.eq("type", 0).or().eq("type", 3));
//		Long homeData2Val = userService.selectCount(wrapper);
//		Map<String, Object> homeData2 = new HashMap<>();
//		homeData2.put("name","frozen total");
//		homeData2.put("title","field.Home_frozen_total");
//		homeData2.put("value",homeData2Val);
//		listData.add(homeData2);
//
//
//		LocalDate today = LocalDate.now();
//		QueryWrapper<User> wrapper3 = new QueryWrapper<>();
//		wrapper3.ge("create_time",today);
//		Long homeData3Val = userService.selectCount(wrapper3);
//		Map<String, Object> homeData3= new HashMap<>();
//		homeData3.put("name","Register today (real name)");
//		homeData3.put("title","field.Home_Register_today");
//		homeData3.put("value",homeData3Val);
//		listData.add(homeData3);
//
//		QueryWrapper<User> wrapper4 = new QueryWrapper<>();
//		wrapper4.eq("status", 1).and(qw -> qw.eq("type", 0).or().eq("type", 3));
//		Long homeData4Val = userService.selectCount(wrapper4);
//		Map<String, Object> homeData4 = new HashMap<>();
//		homeData4.put("name","active number");
//		homeData4.put("title","field.Home_active_number");
//		homeData4.put("value",homeData4Val);
//		listData.add(homeData4);
//
//		Map<String, Object> homeData5 = new HashMap<>();
//		homeData5.put("name","Unfinished recharge amount");
//		homeData5.put("title","field.Home_Unfinished_recharge_amount");
//		homeData5.put("value",rechargeService.getOffRechargeAmount());
//		listData.add(homeData5);
//
//		Map<String, Object> homeData6 = new HashMap<>();
//		homeData6.put("name","Unfinished withdrawal amount");
//		homeData6.put("title","field.Home_Unfinished_withdrawal_amount");
//		homeData6.put("value",withdrawService.getOffWithdrawAmount());
//		listData.add(homeData6);
//
//		Map<String, Object> homeData7 = new HashMap<>();
//		homeData7.put("name","Recharge amount of the day");
//		homeData7.put("title","field.Home_Recharge_amount_of_the_day");
//		homeData7.put("value",rechargeService.getRechargeAmountOfTheDay(today));
//		listData.add(homeData7);
//
//		Map<String, Object> homeData8 = new HashMap<>();
//		homeData8.put("name","Withdrawal amount of the day");
//		homeData8.put("title","field.Home_Withdrawal_amount_of_the_day");
//		homeData8.put("value",withdrawService.getWithdrawAmountOfTheDay(today));
//		listData.add(homeData8);
//
//		Map<String, Object> homeData9 = new HashMap<>();
//		homeData9.put("name","The number of first depositors on the day");
//		homeData9.put("title","field.Home_Number_of_first_depositors_day");
//		homeData9.put("value",rechargeService.getFirstDepositorsCountOfTheDay(today));
//		listData.add(homeData9);
//
//		Map<String, Object> homeData10 = new HashMap<>();
//		homeData10.put("name","First deposit amount of the day");
//		homeData10.put("title","field.Home_First_deposit_amount_day");
//		homeData10.put("value",rechargeService.getFirstDepositAmountOfTheDay(today));
//		listData.add(homeData10);
//
//		Map<String, Object> homeData11 = new HashMap<>();
//		homeData11.put("name","The number of new fundraisers on the day");
//		homeData11.put("title","field.Home_Fundraisers_count_day");
//		homeData11.put("value",capitalService.getTodayFundraisersCount(today));
//		listData.add(homeData11);
//
//		Map<String, Object> homeData12 = new HashMap<>();
//		homeData12.put("name","Profit and loss for delivery on the same day");
//		homeData12.put("title","field.Home_Profit_loss_on_day");
//		homeData12.put("value",capitalService.getProfitAndLoss(today));
//		listData.add(homeData12);
//
//		Map<String, Object> homeData13 = new HashMap<>();
//		homeData13.put("name","Transaction fee income of the day");
//		homeData13.put("title","field.Home_Transaction_fee_income_day");
//		homeData13.put("value",interestLogService.getTransactionFeeIncomeDay(today));
//		listData.add(homeData13);
//
//		Map<String, Object> homeData14 = new HashMap<>();
//		homeData14.put("name","Management fee income of the day");
//		homeData14.put("title","field.Home_Management_fee_income_day");
//		homeData14.put("value",feeLogService.getManagementFeeIncomeDay(today));
//		listData.add(homeData14);
//
//		Map<String, Object> homeData15 = new HashMap<>();
//		homeData15.put("name","time treasure");
//		homeData15.put("title","field.Home_Time_treasure");
//		homeData15.put("value",timebaoAccountService.getTimeTreasure());
//		listData.add(homeData15);
//
//		Map<String, Object> homeData16 = new HashMap<>();
//		homeData16.put("name","Number of positions");
//		homeData16.put("title","field.Home_Number_of_positions");
//		homeData16.put("value",depotService.getNumberOfPositions());
//		listData.add(homeData16);


		return AjaxResult.success(listData);
	}

	

	private List<Map<String, Object>> getMenuLink() {
		List<Map<String, Object>> list = new ArrayList<>();

		return list;
	}
}
