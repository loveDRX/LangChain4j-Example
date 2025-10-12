package com.ai.config.rag;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.rag.query.transformer.QueryTransformer;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 查询扩展 如糖尿病吃什么 可以扩展为糖尿病人的食谱 糖尿病人健康饮食等
 * langchain4j每个组件都有多个实现,包括自定义扩展实现.这里只是使用了一个示例
 */
@Configuration
public class QueryTransformerConfig {

    @Resource(name = "qwenMax")
    private ChatModel chatModel;

    @Bean
    @Primary
    public QueryTransformer queryTransformer() {
        return CompressingQueryTransformer.builder().chatModel(chatModel).build();
    }
}
