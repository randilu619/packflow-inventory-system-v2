package com.wonder.trc20.service;


import com.wonder.trc20.domain.TransactionResult;
import com.wonder.trc20.utils.Credential;
import com.wonder.trc20.utils.Trc20;
import com.wonder.trc20.utils.TronApi;
import com.wonder.trc20.utils.TronKit;


import lombok.extern.java.Log;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.springframework.stereotype.Service;

@Log
@Service
public class Trc20Service {
    public String Trc20Transfer(String privateKey, String toAddress, String amount,String tron_api,String tron_api_key)
            throws Exception {
//		TronKit kit = new TronKit(TronApi.mainNet("0b69ee77-054c-49b9-9c08-cfb54b35149f"),
//				Credential.fromPrivateKey("86112b38f129d950c60f06ecd379e7733aab83efefa60e4912c4c36ae5b9aee1"));

    	if(Credential.fromPrivateKey(privateKey).getAddress().base58.equals(toAddress)) {
          	log.warning("From address " +Credential.fromPrivateKey(privateKey).getAddress().base58+" is the same as "+toAddress);
          	return null;
        }
    	String api=tron_api;
    	String api_key=tron_api_key;
    	
//    	if(!StringUtils.hasText(tron_api)) api=TronConfig.getUrl();
//    	if(!StringUtils.hasText(tron_api_key)) api_key=TronConfig.getTron_api_key();
    	
        TronKit kit = new TronKit(TronApi.mainNet(api,api_key),
                Credential.fromPrivateKey(privateKey));

        String contractAddress = "TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t";
        

        Trc20 token = kit.trc20(contractAddress);

//		System.out.println("query trc20 token info...");
//		String name = token.name();
//		System.out.printf("name: %s\n", name);
//		String symbol = token.symbol();
//		System.out.printf("symbol: %s\n", symbol);
//		BigInteger decimals = token.decimals();
//		System.out.printf("decimals: %s\n", decimals);
//		BigInteger totalSupply = token.totalSupply();
//		System.out.printf("total supply: %s\n", totalSupply);
//
		System.out.printf("from address: %s\n", Credential.fromPrivateKey(privateKey).getAddress().base58);
//		System.out.printf("to address: %s\n", toAddress);
//
//		System.out.println("balance before transfer...");
        BigInteger b1 = token.balanceOf(Credential.fromPrivateKey(privateKey).getAddress().base58);
//		System.out.printf("balance: %s\n", b1);

        System.out.println("transfer usdt to "+toAddress +": amount "+amount );
        log.info("transfer usdt to "+toAddress +": amount "+amount);

        BigInteger value =new BigDecimal(amount).multiply(new BigDecimal(1000000)).toBigInteger();
        if(b1.longValue() < value.longValue()) {
        	
            System.out.println("transfer usdt to "+toAddress +": amount "+amount + " has no enough found, balance is " +b1.longValue()/1000000 );
            log.warning("USDT Balance of " +Credential.fromPrivateKey(privateKey).getAddress().base58+" is " + +b1.longValue()/1000000 + " Need pay is " + amount );
            return null;
        }
        if(Credential.fromPrivateKey(privateKey).getAddress().base58.equals(toAddress)) {
        	log.warning("From address " +Credential.fromPrivateKey(privateKey).getAddress().base58+" is the same as "+toAddress);
        	return null;
        }

        TransactionResult ret = token.transfer(toAddress, value);

//		System.out.printf("token transfer tx result: %s\n", ret);
//
//		System.out.println("balance after transfer...");
//		BigInteger b2 = token.balanceOf(toAddress);
//		System.out.printf("balance: %s\n", b2);
//
//		System.out.println("fetch token events");
//		long since = System.currentTimeMillis() - 60000;
//		ContractEvent[] events = token.events(since);
//		System.out.printf("num of events: %d\n", events.length);
//		for (ContractEvent e : events) {
//			System.out.printf("event name:%s | timestamp: %d\n", e.eventName, e.blockTimestamp);
//			e.resultType.forEach((k, v) -> System.out.printf("\t%s: %s\n", k, e.result.get(k)));
//		}
        return ret.txId;

    }


    public String TrxTransfer(String privateKey, String toAddress, String amount,String tron_api,String tron_api_key)
            throws Exception {
    	
    	if(Credential.fromPrivateKey(privateKey).getAddress().base58.equals(toAddress)) {
          	log.warning("From address " +Credential.fromPrivateKey(privateKey).getAddress().base58+" is the same as "+toAddress);
          	return null;
        }
    	  
    	String api=tron_api;
    	String api_key=tron_api_key;
    	
//    	if(!StringUtils.hasText(tron_api)) api=TronConfig.getUrl();
//    	if(!StringUtils.hasText(tron_api_key)) api_key=TronConfig.getTron_api_key();
    	
        TronKit kit = new TronKit(TronApi.mainNet(api,api_key),
                Credential.fromPrivateKey(privateKey));


        log.info("transfer trx to "+toAddress +": amount "+amount);
        System.out.printf("from address: %s\n", Credential.fromPrivateKey(privateKey).getAddress().base58);
        System.out.println("transfer trx to "+toAddress +": amount "+amount );
        Long balance=kit.getTrxBalance(Credential.fromPrivateKey(privateKey).getAddress().base58);
        Long value =new BigDecimal(amount).multiply(new BigDecimal(1000000)).longValue();

        if(balance <value) {
            System.out.println("transfer TRX to "+toAddress +": amount "+amount + " has no enough found, balance is " +balance/1000000 );
            log.warning("TRX Balance of " +Credential.fromPrivateKey(privateKey).getAddress().base58+" is " + +balance/1000000 + " Need pay is " + amount );
  
            return null;
        }
      

        TransactionResult ret = kit.sendTrx(toAddress,value);//kit.(toAddress, value);
        System.out.printf("token transfer tx result: %s\n", ret);
        return ret.txId;

    }
    
    public String TrxTransfer(String privateKey, String toAddress, String amount,String tron_api,String tron_api_key,String memo)
            throws Exception {
    	
    	String api=tron_api;
    	String api_key=tron_api_key;
    	
//    	if(!StringUtils.hasText(tron_api)) api=TronConfig.getUrl();
//    	if(!StringUtils.hasText(tron_api_key)) api_key=TronConfig.getTron_api_key();
    	
        TronKit kit = new TronKit(TronApi.mainNet(api,api_key),
                Credential.fromPrivateKey(privateKey));


        log.info("transfer trx to "+toAddress +": amount "+amount);
        System.out.printf("from address: %s\n", Credential.fromPrivateKey(privateKey).getAddress().base58);
        System.out.println("transfer trx to "+toAddress +": amount "+amount );
        Long balance=kit.getTrxBalance(Credential.fromPrivateKey(privateKey).getAddress().base58);
        Long value =new BigDecimal(amount).multiply(new BigDecimal(1000000)).longValue();

        if(balance <value) {
            System.out.printf("Balance is %d,but need pay %d", balance,value);
            return null;
        }

        TransactionResult ret = kit.sendTrx(toAddress,value,memo);//kit.(toAddress, value);
        System.out.printf("token transfer tx result: %s\n", ret);
        return ret.txId;

    }
}
