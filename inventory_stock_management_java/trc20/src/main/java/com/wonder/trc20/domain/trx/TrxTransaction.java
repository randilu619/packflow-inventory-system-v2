package com.wonder.trc20.domain.trx;

import java.util.List;

import lombok.Data;


@Data
public class TrxTransaction {

   private List<Ret> ret;
   private List<String> signature;
   private String txID;
   private int net_usage;
   private String raw_data_hex;
   private long net_fee;
   private int energy_usage;
   private long blockNumber;
   private long block_timestamp;
   private int energy_fee;
   private int energy_usage_total;
   private Raw_data raw_data;
   private List<String> internal_transactions;

}
