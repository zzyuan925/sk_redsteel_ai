package com.sk.redsteel.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zzy
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI redsteelAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("不锈钢红坯缺陷AI检测系统")
                        .description("不锈钢红坯缺陷AI检测系统后端接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("zzy")
                        )
                );
    }
}