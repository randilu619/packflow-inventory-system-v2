package com.wonder.trc20.domain.trx;

import lombok.Data;

@Data
public class Value {
	private long amount;
    private String owner_address;
    private String to_address;

}
