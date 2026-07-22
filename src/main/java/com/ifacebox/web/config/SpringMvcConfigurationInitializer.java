package com.ifacebox.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class SpringMvcConfigurationInitializer implements WebMvcConfigurer {
    @Resource
    OsConfig osConfig;
    /**
     * 配置静态访问资源
     * @param registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/"+osConfig.adsPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.adsPath);
        registry.addResourceHandler("/poiPhoto/**").addResourceLocations("file:"+osConfig.rootPath+"poiPhoto/");
        registry.addResourceHandler("/"+osConfig.cmsPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.cmsPath);
        registry.addResourceHandler("/"+osConfig.qualificationPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.qualificationPath);
        registry.addResourceHandler("/"+osConfig.photoPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.photoPath);
        registry.addResourceHandler("/"+osConfig.billPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.billPath);
        registry.addResourceHandler("/"+osConfig.contractPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.contractPath);
        registry.addResourceHandler("/"+osConfig.annexPath+"/**").addResourceLocations("file:"+osConfig.rootPath+osConfig.annexPath);
    }
}

