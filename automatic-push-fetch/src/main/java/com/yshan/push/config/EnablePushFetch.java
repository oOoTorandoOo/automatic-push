package com.yshan.push.config;

import com.yshan.push.config.PushFetchConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 在启动类不位于 com.yshan.push 下的项目中开启内容拉取。
 * 本仓库的 PushApplication 已扫描该包，不必再加本注解，否则 Mapper 会注册两次。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(PushFetchConfiguration.class)
public @interface EnablePushFetch {
}
