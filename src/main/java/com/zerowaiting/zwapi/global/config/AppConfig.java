package com.zerowaiting.zwapi.global.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        // 매칭 전략 설정 (이름 똑같아야 매칭되도록)
        modelMapper.getConfiguration()
                .getMatchingStrategy();
        return modelMapper;
    }
}
