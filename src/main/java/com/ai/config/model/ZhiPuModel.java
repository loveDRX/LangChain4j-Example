package com.ai.config.model;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ZhiPuModel {

    @Bean("zhipu")
    public ChatModel zpModel() {
        return OpenAiChatModel.builder()
                .baseUrl("https://api.siliconflow.cn/v1")
                .modelName("THUDM/GLM-4.1V-9B-Thinking")
                .apiKey("sk-ebttkkrxsvpqgavrgkrhsoavclmknkxsysvuiexafgchmmlx")
                .build();
    }
}
