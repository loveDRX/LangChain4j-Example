package com.ai.config.rag;

import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.content.injector.ContentInjector;
import dev.langchain4j.rag.content.injector.DefaultContentInjector;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * langchain4j每个组件都有多个实现,包括自定义扩展实现.这里只是使用了一个示例
 */
@Configuration
public class ContentInjectorConfig {

    @Bean
    public ContentInjector contentInjector() {
        return DefaultContentInjector.builder()
                .promptTemplate(PromptTemplate.from("{{userMessage}}\n{{contents}}"))
                .build();
    }
}
