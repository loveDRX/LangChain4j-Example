package com.ai.config.model;

import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeepSeekModel {
    @Value("${llm.zhipu.api-key}")
    private String zhipuApiBaseKey;
    @Value("${llm.qwen.api-key}")
    private String qwenApiKey;

    @Bean("deepseek8B")
    public ChatModel deepseek8B() {
        return OpenAiChatModel.builder()
                .baseUrl("https://api.siliconflow.cn/v1")
                .modelName("deepseek-ai/DeepSeek-R1-0528-Qwen3-8B")
                .apiKey("sk-ebttkkrxsvpqgavrgkrhsoavclmknkxsysvuiexafgchmmlx")
                .build();
    }

    @Bean("deepseekV25")
    public StreamingChatModel deepseek8BStream() {
        return OpenAiStreamingChatModel.builder()
                .baseUrl("https://api.siliconflow.cn/v1")
                .modelName("deepseek-ai/DeepSeek-V2.5")
                .apiKey(zhipuApiBaseKey)
                .build();
    }

    @Bean("deepseekV3")
    public StreamingChatModel deepseekV3() {
        return QwenStreamingChatModel.builder()
                .modelName("deepseek-v3")
                .apiKey(qwenApiKey)
                .build();
    }
}
