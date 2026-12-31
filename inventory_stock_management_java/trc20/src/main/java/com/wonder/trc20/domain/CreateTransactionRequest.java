package com.wonder.trc20.domain;

import com.google.gson.annotations.SerializedName;

public class CreateTransactionRequest{
  @SerializedName("to_address")
  public String toAddress = "";
  
  @SerializedName("owner_address")
  public String ownerAddress = "";
  
  //Add 2022.6.27
  @SerializedName("memo")
  public String memo = "";
  
  @SerializedName("amount")
  public long amount = 0;
  
  @SerializedName("permission_id")
  public int permissionId = 0;
  
  @SerializedName("visible")
  public boolean visible = false;
  
  public CreateTransactionRequest(String toAddress,long amount,String ownerAddress){
    this.toAddress = toAddress;
    this.amount = amount;
    this.ownerAddress = ownerAddress;
  }
  
  //Add 2022.6.27
  public CreateTransactionRequest(String toAddress,long amount,String ownerAddress,String memo){
	    this.toAddress = toAddress;
	    this.amount = amount;
	    this.ownerAddress = ownerAddress;
	    this.memo=memo;
	  }
}