package com.wonder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import springfox.documentation.oas.annotations.EnableOpenApi;

@EnableOpenApi
@EnableTransactionManagement
@EnableScheduling
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class WalletApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WalletApiApplication.class, args);
		System.out.println("(♥◠‿◠)ﾉﾞ  Wallet Api Application API Started   ლ(´ڡ`ლ)ﾞ  \n");
	}

}

