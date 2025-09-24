package com.ai.config.aiservice;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiServiceConfig {

    @Bean
    public com.ai.service.AiService aiService(ChatModel qwen) {
        return AiServices.create(com.ai.service.AiService.class, qwen);
    }
}
