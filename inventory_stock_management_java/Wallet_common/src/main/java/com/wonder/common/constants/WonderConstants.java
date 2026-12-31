package com.wonder.common.constants;

import java.net.URI;

public interface WonderConstants {

	interface FlowLogType {
		int USDT_RECHARGE = 1;
		int TRX_RECHARGE = 2;
		int USDT_WITHDRAW = 3;
		int TRX_WITHDRAW = 4;

	}

	interface DefaultChatAttributes {
		String DEFAULT_EMAIL = "";
		String DEFAULT_PHONE = "000000000000";
		String DEFAULT_AVATAR = "https://wycy.oss-ap-southeast-1.aliyuncs.com/chat-space/f6625c68fa7e45adbcf7c8a91d33ec17.png";
		String DEFAULT_GENDER = "1";
		String DEFAULT_CODE = "1001";
		String DEFAULT_TYPE = "0";
		String DEFAULT_GRADE = "0";
		String DEFAULT_STATE = "0";
		String DEFAULT_FEATURE = "0";
		String DEFAULT_AGENT = "0";
		String DEFAULT_PASSWORD_MISMATCH = "0";
		String DEFAULT_LAST_LOGIN="0";

	}

	String ORG_TOKEN = "Y2B5IRUPHCHNFLOU50QSWL";
	String CHAT_CODE="1001";
	String ORG_TOKEN_KEY = "org_token";
	String CHAT_CODE_KEY = "chat_code";

}
