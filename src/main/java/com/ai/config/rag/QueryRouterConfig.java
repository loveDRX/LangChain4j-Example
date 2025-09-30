package com.ai.config.rag;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.router.QueryRouter;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

/**
 * 构造检索路由
 */
@Configuration
public class QueryRouterConfig {
    @Resource(name = "qwenMax")
    private ChatModel chatModel;
    @Resource(name = "selfContentRetriever")
    private ContentRetriever contentRetriever;
    /**
     * 构造默认的检索路由
     */
    @Bean
    public QueryRouter queryRouter(){
        HashMap<ContentRetriever, String> map = new HashMap<>();
        map.put(contentRetriever, "lol");
        return LanguageModelQueryRouter.builder()
                .chatModel(chatModel)
                .retrieverToDescription( map)
                .build();
    }
}
