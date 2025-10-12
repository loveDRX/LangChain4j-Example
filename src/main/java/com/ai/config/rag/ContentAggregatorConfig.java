package com.ai.config.rag;

import dev.langchain4j.rag.content.aggregator.ContentAggregator;
import dev.langchain4j.rag.content.aggregator.DefaultContentAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * langchain4j每个组件都有多个实现,包括自定义扩展实现.这里只是使用了一个示例
 */
@Configuration
public class ContentAggregatorConfig {

    @Bean
    public ContentAggregator contentAggregator() {
        return new DefaultContentAggregator();
    }
}
