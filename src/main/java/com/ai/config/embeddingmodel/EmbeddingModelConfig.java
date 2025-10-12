package com.ai.config.embeddingmodel;

import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 嵌入模型配置
 * @author:wjl
 * @see:
 * @since:
 * @date:2025-03-05-15:22
 * @description:com.study.langchain4jspringboot.ai.config.embedding
 * @version:1.0
 */
@Configuration
public class EmbeddingModelConfig {

    @Value("${llm.qwen.api-key}")
    private String qwenApiKey;
    @Value("${llm.qwen.modelName}")
    private String modelName;

    @Bean
    @Primary
    public EmbeddingModel bgeSmallEnV15QuantizedEmbeddingModel(){
        return new BgeSmallEnV15QuantizedEmbeddingModel();
    }

    @Bean
    public EmbeddingModel allMiniLmL6V2EmbeddingModel(){
        return new AllMiniLmL6V2EmbeddingModel();
    }

    /**
     * 千问嵌入模型
     * @return
     */
    @Bean
    public EmbeddingModel qwenEmbeddingModel (){
        return QwenEmbeddingModel.builder()
                .apiKey(qwenApiKey)
                .modelName(modelName)
                .build();
    }

}
