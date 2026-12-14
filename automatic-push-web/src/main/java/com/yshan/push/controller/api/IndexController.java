package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.service.IndexService;
import com.yshan.push.service.VariableConfigService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * app 首页控制
 *
 * @author lengleng
 * @date 2023/6/8
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/index")
@Tag(description = "App 页面控制", name = "app index")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class IndexController {

	private final VariableConfigService variableConfigService;
	private final IndexService indexService;

	/**
	 * 首页
	 * @return Object
	 */
	@Inner(value = false)
	@GetMapping("/index")
	public R index() {
		Map<String, Object> detail = indexService.index();
		return R.ok(detail);
	}

}
