package com.wonder.trc20.utils;


import com.wonder.trc20.domain.*;

import java.util.Map;
import java.util.HashMap;


public class TronApi{
  private NodeClient fullNode;
  private NodeClient solidityNode;
  private NodeClient eventNode;
  
  public TronApi(String fullNodeUrl,String solidityNodeUrl,String eventNodeUrl){
    fullNode = new NodeClient(fullNodeUrl);
    solidityNode = new NodeClient(solidityNodeUrl);
    eventNode = new NodeClient(eventNodeUrl);
  }
  
  public TronApi(NodeClient fullNode, NodeClient solidityNode, NodeClient eventNode){
    this.fullNode = fullNode;
    this.solidityNode = solidityNode;
    this.eventNode = eventNode;
  }
  
  public TronApi(String url){
    this(url,url,url);
  }
  
  public TronApi(NodeClient client){
    this(client, client, client);
  }
  
  public static TronApi mainNet(){
    return mainNet("");
  }
  
  public static TronApi mainNet(String apikey){
    NodeClient client = NodeClient.mainNet(apikey);
    return new TronApi(client);
  }
  /**
   * Add by lu for get from yml
   * @param url
   * @param apikey
   * @return
   */
  public static TronApi mainNet(String url,String apikey){
	    NodeClient client = NodeClient.mainNet(url,apikey);
	    return new TronApi(client);
	  }
  
  public static TronApi testNet(){
    NodeClient client = NodeClient.testNet();
    return new TronApi(client);
  }
  
  public TransferTransaction createTransaction(String to, long amount, String owner) throws Exception{
    CreateTransactionRequest req = new CreateTransactionRequest(
      Address.decode(to), amount,Address.decode(owner));
    return fullNode.post(TransferTransaction.class,"wallet/createtransaction",req);
  }
  //Add 2022.6.27 for memo
  public TransferTransaction createTransaction(String to,long amount,String owner,String memo) throws Exception{
	    CreateTransactionRequest req = new CreateTransactionRequest(
	      Address.decode(to), amount,Address.decode(owner),memo);
	    return fullNode.post(TransferTransaction.class,"wallet/createtransaction",req);
	  }
  
  public Account getAccount(String address) throws Exception{
    AccountRequest req = new AccountRequest(Address.decode(address));
    return fullNode.post(Account.class,"wallet/getaccount",req);
  }
  
  
  public boolean broadcastTransaction(Object tx) throws Exception{
    ApiResult ret = fullNode.post(ApiResult.class,"wallet/broadcasttransaction",tx);
    return ret.result;
  }
  
  public TriggerContractResponse triggerConstantContract(String contractAddress,String functionSelector,String parameter,String ownerAddress) throws Exception{
    TriggerContractRequest req = new TriggerContractRequest(
      Address.decode(contractAddress),functionSelector,parameter,Address.decode(ownerAddress));
    return fullNode.post(TriggerContractResponse.class,"wallet/triggerconstantcontract",req);
  }
    
  public TriggerContractResponse triggerSmartContract(String contractAddress,String functionSelector,String parameter,String ownerAddress) throws Exception{
    TriggerContractRequest req = new TriggerContractRequest(
      Address.decode(contractAddress),functionSelector,parameter,Address.decode(ownerAddress));
    return fullNode.post(TriggerContractResponse.class,"wallet/triggersmartcontract",req);
  }
  
  public ContractEvent[] getContractEvents(String contractAddress,long since) throws Exception{
    String api = String.format("event/contract/%s",contractAddress);
    Map<String,String> params = new HashMap<String,String>();
    params.put("since",Long.toString(since));
    params.put("sort","block_timestamp");
    return eventNode.get(ContractEvent[].class,api,params);
  }
    
}
