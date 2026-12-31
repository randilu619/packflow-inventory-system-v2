package com.wonder.enums;

public enum FlowLogTypeEnum {

	RECHARGE(1), // user charge
	ADMIN_PLUS(2), // admin increase
	WITHDRAW(3), // withdraw
	ADMIN_MINUS(4), // admin deduct
	COMMISSION(5), // commission income
	EXPENSE(6), // expense outcome
	WARRANTY_FROZEN(7), // warranty frozen
	WARRANTY_UNFROZEN(8), // warranty unfrozen
	ORDER_INCOME(9), // order income
	ORDER_RETURN(10), // order cancel return
	WITHDRAW_CANEL(11), // withdraw cancel return
	REDPACKET_DISTRIBUTE(12), // red packet distribute
	BOMD_INCOME(13), // boom income
	REDPACKET_INCOME(14), // red packet income
	REDPACKET_BONUS(15), //red packet bonus income
	BOMD_LOSS(16),// touch bom luss
	PHONE_RECHARGE(17), // Phone recharge withdraw
	PHONE_RECHARGE_CANCEL(18),// phone recharge cancel
	REDPACKET_MONEY_RETURN(19), //red packet distribute money return
	WITHDRAW_FEE(20), // Withdraw fee
	COMMISSION_RETURN(21), // commission income
	PRAGMATIC_DEPOSIT(22), // Withdraw fee
	PRAGMATIC_WITHDRAW(23); // commission income

	private int code;

	FlowLogTypeEnum(int code) {
		this.code = code;
	}

	public int getCode() {
		return code;
	}

}
