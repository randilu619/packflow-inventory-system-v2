package com.wonder.utils;

public class PhoneUtils {

    public static String phoneHandling(String phoneNumber){
        return "****" + phoneNumber.substring(4);
    }

}
