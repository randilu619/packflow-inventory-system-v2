package com.wonder.trc20.domain;

import java.io.Serializable;

import lombok.Data;

@Data
public class Trc20Transaction implements Serializable	{
	
	private static final long serialVersionUID = 1L;

	private String transaction_id;

	private TokenInfo token_info;

	private long blockTimestamp;
	
	private String from;
	
	private String to;
	
	private String type;
	
	private String value;
}
