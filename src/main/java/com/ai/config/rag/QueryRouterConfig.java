package com.ai.config.rag;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.router.QueryRouter;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.HashMap;

/**
 * 构造检索路由
 * langchain4j每个组件都有多个实现,包括自定义扩展实现.这里只是使用了一个示例
 */
@Configuration
public class QueryRouterConfig {
    @Resource(name = "qwenMax")
    private ChatModel chatModel;
    @Resource
    private ContentRetriever contentRetriever;


    @Bean
    public QueryRouter defaultQueryRouter(){
        return new DefaultQueryRouter(contentRetriever);
    }

    @Primary
    @Bean
    public QueryRouter queryRouter(){
        HashMap<ContentRetriever, String> map = new HashMap<>();
        /**
         *
         */
        map.put(contentRetriever, "contentRetriever的描述,LanguageModelQueryRouter选择路由根据描述返回符合的contentRetriever");
        return LanguageModelQueryRouter.builder()
                .chatModel(chatModel)
                .retrieverToDescription( map)
                .build();
    }
}
