package com.wonder.trc20.domain;

import java.io.Serializable;

import lombok.Data;

@Data
public class TokenInfo implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String symbol;
	
	private String address;
	
	private int decimals;
	
	private String name;

}
