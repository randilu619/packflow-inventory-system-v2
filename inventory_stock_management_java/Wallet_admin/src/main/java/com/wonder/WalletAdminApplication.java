package com.wonder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import springfox.documentation.oas.annotations.EnableOpenApi;

@EnableOpenApi
@EnableTransactionManagement
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
@EnableScheduling
public class WalletAdminApplication {

	public static void main(String[] args) {
		SpringApplication.run(WalletAdminApplication.class, args);
		System.out.println("(♥◠‿◠)ﾉﾞ  Wallet Admin Application-Service-Vue Started   ლ(´ڡ`ლ)ﾞ  \n");
	}

}
