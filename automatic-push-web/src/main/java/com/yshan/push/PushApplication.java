package com.yshan.push;

import com.yshan.common.feign.annotation.EnableHxjFeignClients;
import com.yshan.common.job.annotation.EnableHxjXxlJob;
import com.yshan.common.security.annotation.EnableHxjResourceServer;
import com.yshan.common.swagger.annotation.EnableOpenApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author  Liu
 * 推送管理系统
 */
@Slf4j
@EnableHxjXxlJob
@EnableOpenApi("push")
@EnableTransactionManagement
@EnableHxjFeignClients
@EnableHxjResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class PushApplication {

	public static void main(String[] args) {
		SpringApplication.run(PushApplication.class, args);
	}

}
