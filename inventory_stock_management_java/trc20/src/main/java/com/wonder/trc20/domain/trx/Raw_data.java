package com.wonder.trc20.domain.trx;

import java.util.List;

import lombok.Data;

@Data
public class Raw_data {
	
	private List<Contract> contract;
	
    private String ref_block_bytes;
    
    private String ref_block_hash;
    
    private long expiration;
    
    private long timestamp;

}
