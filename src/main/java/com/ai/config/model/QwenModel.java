package com.ai.config.model;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.image.ImageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class QwenModel {

    @Value("${llm.qwen.api-key}")
    private String qwenApiKey;
    @Value("${llm.zhipu.api-key}")
    private String zhipuApiBaseKey;

    @Bean("qwen")
    public ChatModel openAiChatModel() {
        return OpenAiChatModel.builder()
                .baseUrl("https://api.siliconflow.cn/v1")
                .modelName("Qwen/Qwen3-8B")
                .apiKey(zhipuApiBaseKey)
//                .timeout( Duration.ofSeconds(20))
//                .maxRetries(2)
//                .logRequests(true)
//                .logResponses(true)
//                .listeners(ListUtil.of(new SelfChatModelListener()))
                .build();
    }

    @Bean("qwenLong")
    public ChatModel qwenLong() {
        return OpenAiChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .modelName("qwen-long")
                .apiKey(qwenApiKey)
                .build();
    }

    @Bean("qwenPlus")
    public ChatModel qwenPlus() {
        return QwenChatModel.builder()
                .modelName("qwen-plus")
                .apiKey(qwenApiKey)
                .build();
    }

    @Bean("qwenMax")
    public ChatModel qwenMax() {
        return QwenChatModel.builder()
                .modelName("qwen-max")
                .apiKey(qwenApiKey)
                .build();
    }

    @Bean("qwenMaxStream")
    public StreamingChatModel qwenMaxStream() {
        return QwenStreamingChatModel.builder()
                .modelName("qwen-max")
                .apiKey(qwenApiKey)
                .build();
    }


    @Bean("qwenWanxV1")
    public ImageModel qwenWanxV1() {
        return WanxImageModel.builder()
                .modelName("wanx-v1")
                .apiKey(qwenApiKey)
                .build();
    }
}
