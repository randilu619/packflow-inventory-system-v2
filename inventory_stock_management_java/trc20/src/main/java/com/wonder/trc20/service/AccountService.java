package com.wonder.trc20.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;


import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Service
public class AccountService {
	
    private  OkHttpClient okHttpClient = new OkHttpClient();
	
	public Map<String, BigDecimal> getAccount(String address,String trongrid_url,String tron_api_key){
		
		String trongridUrl=trongrid_url +"/v1/accounts/"+address;

		Request request = new Request.Builder()
	            .url(trongridUrl)
	            .get()
	            .addHeader("Accept", "application/json")
	            .addHeader("TRON-PRO-API-KEY",tron_api_key)
	            .build();
		
		 try {
			Response response = okHttpClient.newCall(request).execute();
			JSONObject retJson=JSONObject.parseObject(response.body().string());
			
			if(retJson.containsKey("success") && retJson.getBoolean("success")) {
				JSONArray data=retJson.getJSONArray("data");
				if(data.size()>0) {
					JSONObject account=data.getJSONObject(0);
					Map<String, BigDecimal> retMap=new HashMap<String, BigDecimal>();
					if(account.containsKey("balance")) {
						retMap.put("trx", new BigDecimal( account.getLong("balance")).divide(new BigDecimal(1000000)));
						if(account.containsKey("trc20")) {
							JSONArray trc20=account.getJSONArray("trc20");
							if(trc20!=null && trc20.size() >0) {
								for(int i=0;i< trc20.size();i++) {
									JSONObject trc20Item=trc20.getJSONObject(i);
									if(trc20Item!=null && trc20Item.containsKey("TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t")) {
										retMap.put("usdt", new BigDecimal(trc20Item.getLong("TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t")).divide(new BigDecimal(1000000)));
									}
									
								}
							}
						}
					}
					return retMap;
					
					
				}
			}
		//	String blockid=retJson.get("blockID").toString();
			System.out.println("----Account info----" + retJson.toJSONString());
			return null;
		
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
		
	}

}
