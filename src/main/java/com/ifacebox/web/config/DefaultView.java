package com.ifacebox.web.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 默认跳转到网站首页
 * 访问[/,/index,/index.html]某一个地址跳转到网站首页
 */
@Configuration
public class DefaultView implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("views/home/index.html");
        registry.addViewController("/index").setViewName("views/home/index.html");
        registry.addViewController("/index.html").setViewName("views/home/index.html");
        registry.setOrder(Ordered.HIGHEST_PRECEDENCE);
    }
}