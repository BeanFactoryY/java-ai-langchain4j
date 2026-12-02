package com.atguigu.java.ai.langchain4j.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfiguration {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("小智医疗 - 接口文档")
                        .description("XiaozhiApp")
                        .version("V1.0")
                        .contact(new Contact().name("Zhangleixin"))
                );
    }

    //如若要新增接口模块，复制以下内容，进行配置即可
    @Bean
    public GroupedOpenApi allAPI() {
        return GroupedOpenApi.builder()
                .group("全部接口")                          // ← 下拉框显示的名字
                .displayName("XiaozhiApp")             // 可选，悬停/展示名
                .packagesToScan("com.atguigu.java.ai.langchain4j")
                .build();
    }

}
