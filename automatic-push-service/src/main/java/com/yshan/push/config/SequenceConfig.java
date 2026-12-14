package com.yshan.push.config;

import com.yshan.common.sequence.builder.DbSeqBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * @author shilei
 * @date 2024-07-01
 */
@Configuration
public class SequenceConfig {

	@Bean
	public AdminSequence adminSequence(DataSource dataSource) {
		return new AdminSequence(DbSeqBuilder
				.create()
				// 定义切片规则
				.bizName(new HxjBizName())
				// 注入数据源
				.dataSource(dataSource)
				// 每次获取数据的个数
				.step(1000)
				// 重试次数
				.retryTimes(3)
				// 存储表名信息
				.tableName("tb_sequence")
				.build());
	}
}
