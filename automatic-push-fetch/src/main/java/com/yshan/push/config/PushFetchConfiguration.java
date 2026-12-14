package com.yshan.push.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 注册拉取模块的组件与 Mapper。由 {@link EnablePushFetch} 引入。
 * 放在 com.yshan.push 之外，避免本仓库启动类重复扫描。
 */
@Configuration
@ComponentScan(basePackages = {
        "com.yshan.push.assets.fetch",
        "com.yshan.push.assets.router",
        "com.yshan.push.assets.service",
        "com.yshan.push.assets.service.impl",
        "com.yshan.push.translate.router",
        "com.yshan.push.translate.client",
        "com.yshan.push.translate.service",
        "com.yshan.push.translate.service.impl"
})
// 声明了 MapperScan 后，MyBatis 不再自动扫描启动类所在包，业务 Mapper 必须写在这里。
@MapperScan({
        "com.yshan.push.mapper",
        "com.yshan.push.assets.mapper",
        "com.yshan.push.translate.mapper"
})
public class PushFetchConfiguration {
}
