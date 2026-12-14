package com.yshan.push.service.impl;

import com.yshan.push.service.IndexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * app 页面控制
 *
 * @author Liuzl
 * @date 2023/6/8
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndexServiceImpl implements IndexService {



	/**
	 * 商城首页 首页数据
	 */
	@Override
	public Map<String, Object> index() {
		Map<String, Object> response = new LinkedHashMap<>();
		long startTime = System.currentTimeMillis();

//		response.put("strategyStats", strategyStatsDTO);

		log.info("首页加载完成，总耗时: {}", System.currentTimeMillis() - startTime);

		return response;
	}

}
