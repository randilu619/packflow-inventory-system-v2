package com.wonder.trc20.domain;


import java.util.List;

import lombok.Data;


@Data
public class Block {

 
    private String blockID;

    private BlockHeader block_header;
    
    private List<Transactions> transactions;
    
    public class BlockHeader{
    	
    }
    
    public class  Transactions {
		
	}
   

}

