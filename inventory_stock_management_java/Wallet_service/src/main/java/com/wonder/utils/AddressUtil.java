package com.wonder.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class AddressUtil {

    public static String getAdminUrl(){

        String url = "http://";

        try {
            // Get the local host address
            InetAddress localhost = InetAddress.getLocalHost();
            String serverAddress = localhost.getHostAddress();

            url += serverAddress;
        } catch ( UnknownHostException e) {
            System.err.println("Unable to determine server address: " + e.getMessage());
        }

        return url;
    }

}
