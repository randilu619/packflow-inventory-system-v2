package com.wonder.common.common;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.*;
import java.util.stream.Collectors;

public class CommonMethods {
    public static String randOrder(int id) {
        String number = System.currentTimeMillis() + String.format("%05d", id);
        char[] numberChars = number.toCharArray();
        shuffleArray(numberChars);
        number = new String(numberChars);

        Random random = new Random();
        int startIndex = random.nextInt(number.length() - 9);  // Adjusted to ensure a valid range
        int endIndex = startIndex + 5;

        String randomOrder = number.substring(startIndex, endIndex) + "-" + number.substring(endIndex, endIndex + 5);

        return randomOrder;
    }

    public static void shuffleArray(char[] array) {
        Random random = new Random();
        for (int i = array.length - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            char temp = array[index];
            array[index] = array[i];
            array[i] = temp;
        }
    }
    public static String priceFill(double num) {
        return String.format("%.2f", num);
    }

    public static String createCurl(String url, String data) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(data, httpHeaders);
        ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
        String response = responseEntity.getBody();

        return response;
    }

    public static String createSign(String data) throws Exception {
        String key = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQCylrVrkZysKNP+0sx7z7Q8g5+I/58V8gppZGJDzXYbtXcD+HnGIc+iuJ04gGxRhqDLZrrNLnMJ1leVSGC9FZx0juYKatMWwAlv+K1tQKumY9oNLT++RETye1PA8J/Lh/2eKHIl4TBxpGL8LbduYjr7d+zvsADNxDHcPcp+JAR2FsIh7hM2ixYXHHih3A4Gh45R7EGAn2Ltstvjfl8Ih9qu5TUMD6CsrzQ63gKQMfTgrFtL86CWklxRK2WyVN9vQcVzxgxZvY/z/Bgqsl/kmv1fLZfup/SimWK3/rAXoOcpXATbIksUcTXl/mjnL8CRMruwXNfAkzrgg0iz3vMJMBtHAgMBAAECggEBAJ3XK8NF8CYM88l+ADLRkagGYUNRQgbAZMlfaqYoeuHkkasVunMOQRi9eF+Oya2IgqcjRajBC/W+1qvfS3jzF9PA1LqSTb0Gv5CSRp2QEeW+zOLmgjck2ZdCvvSA94qIx/Q4JSMrk4htVPszYLMT6LOG/AegFCXI6JSSnFy+cp725QDe0G1A84qMLx/1wYpltKmptoe9CP5WmfoGGYA4WwKarWu65QoBnvnKwV/lgjRxJ+Dc1O+BJtifr/cVaR/uUGVi49Ab8hLEJNRlGwBvtkRSH3y7SrTg7DjlbEBHQ+i5bN1VY9/6zLcAHue6iQqCcBP7hZyCWH7WOyVmZYrkhbECgYEA6RjeSKmUN6UqV+RjiUSsfMDl10cMwOt/+26oq90wqLC5ao8eNvjqQWiVuhq/oGum30ebL3VfpHf3fYI/UYUZ/9rswkoTWElsvYmkm4UWIKeYy5yO1aWh/inhT15/Cjfrw2OreLuuI0KtVZWJpCzkQwpuq9MMlArg8H3ASqJW47kCgYEAxCLHzpA6kfgxuCuZtB9APACg8E1ZKAY48G0gZO037xsboxJci+bpJUdjCfdgVSWUspzq+OQuDcosbkShKWNSpUJ95O42rGdtxVOAlWzSzL6Lft8HYOt+IC3rAZ0HoItJEGIKeijb1mc9sPXGgzBCLFYhd8zNkc4Ro/qx7PMMdv8CgYEApy1Bx0VwWxRnMRBJXxrUxsimT2bSu85rRM4RxOlny6Sr5sPsfKq7f9vdftNOWmS7EupNX5VD2jZ8VxTCCtp2Ui0WnyX3h9tpVOrSFwQ1YYgyKt4HBy266AnrYTw5yv9eZQ0n3vhkJT/eB0KvrALSV061HyDHpanDuFfIQP77aGkCgYBr4G1hUbbFPmuqTmDVzzJ3Tik2wnQ9LV737i2ZFVhkbNaAlMLOOA0X8fGpM6SKcIcezmv2xRoHf6F8bMbviq+UMcQovFTZ8nFPzSO2DArNjigPegAG8L+IV3kghAwD41gmaKY2lm6DuHkX8bZjxZE/7Yeu6rhOb7cIKATgvLWoZQKBgQCr8pD+o6ndGbKKnuOsDN9ljxqf20w93323ko5i8usukaaQU+opU/3TrWQMno+LhPZy6OXiLQkPH+/Dtvu+xpQR7QkR+MTzxVLAdHfqN3HUVP1omVcbpkwGPryQU69BvGS8wj7U/lbR4OKlhcS4qALOvxux3JYZGUCvZTnjK5z62A==";

        // Remove line breaks and decode the base64-encoded private key
        byte[] keyBytes = Base64.getDecoder().decode(key.replaceAll("\\n", ""));

        // Create the PKCS8EncodedKeySpec from the private key bytes
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);

        // Get the RSA key factory and generate the private key
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

        // Create the Signature instance
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);

        // Sign the data
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] signBytes = signature.sign();

        // Encode the sign bytes as base64
        return Base64.getEncoder().encodeToString(signBytes);
    }
    public static String getSignTrueRSA2(Map<String, Object> parameters) throws Exception {
        if (parameters != null && !parameters.isEmpty()) {
            Map<String, Object> sortedParameters = new TreeMap<>(parameters);
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Object> entry : sortedParameters.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue().toString();
                if (value != null && !value.isEmpty() && !key.equals("signature") && !key.equals("mhtSignature")) {
                    sb.append(key).append('=').append(value).append('&');
                }
            }
            String str = sb.toString();
            str = str.substring(0, str.length() - 1);
            str = str +"&key=FE86B72469195BFB54812C38BD2584E5";

            return createSign(str);
        }
        return null;
    }

    public static String formatMoney(Long money) {
        String str;
        if (money >= 10 && money < 100) {
            str = (money / 10) + "十";
        } else if (money >= 100 && money < 1000) {
            str = (money / 100) + "百";
        } else if (money >= 1000 && money < 10000) {
            str = (money / 1000) + "千";
        } else if (money >= 10000) {
            str = (money / 10000) + "万";
        } else {
            str = Long.toString(money);
        }
        return str;
    }

    public static List<List<Double>> sortMapListConvertMapToList(List<Map<String,Object>> list){
        List<Map<String, Object>> sortedList = list.stream()
                .sorted(Comparator.comparing(map -> Integer.parseInt(map.get("times").toString()),Comparator.reverseOrder()))
                .collect(Collectors.toList());
        List<List<Double>> dobleList=new ArrayList<>();
        for (Map<String,Object> map:sortedList) {
            List<Double> innerList=new ArrayList<>();
            innerList.add(Double.parseDouble(map.get("times").toString()));
            innerList.add(Double.parseDouble(map.get("rate").toString()));
            dobleList.add(innerList);
        }
        return dobleList;

    }
}
