package com.zerowaiting.zwapi.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String projectRoot = System.getProperty("user.dir");
        String resourceLocation = "file:" + projectRoot + "/";
        // userImages/** 뒤에 오는 요청은 모두 정적 리소스 요청으로 인식
        registry.addResourceHandler("/userImages/**")
                .addResourceLocations(resourceLocation + "userImages/"); // 해당 리소스의 실제 파일의 위치
    }
}

