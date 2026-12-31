package com.wonder.trc20.domain;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class BetResult {
	
	/**
	 * 返还总额
	 */
	BigDecimal return_amount;
	/**
	 * 投注结果 0-Loss 1-Win 2-Tie 5-uneffect bet
	 */
	int result_type;
	
	/**
	 * 用户赢的总额
	 */
	BigDecimal win_amount;
	
	/**
	 * 用户输的总额
	 */
	BigDecimal loss_amount;
	/**
	 * 无效投注抽取的用户费用
	 */
	BigDecimal fee_amount;
	
	/**
	 * 输赢说明
	 */
	String remark;

}
