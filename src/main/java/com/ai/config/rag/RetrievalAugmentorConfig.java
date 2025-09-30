package com.ai.config.rag;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 增强知识库配置,比较复杂
 */
@Configuration
public class RetrievalAugmentorConfig {

    @Resource(name = "qwenMax")
    private ChatModel chatModel;
    //    @Resource(name = "selfQueryRouter")
//    private QueryRouter queryRouter;
    @Autowired
    private QueryRouter queryRouter;
    @Resource(name = "selfContentRetriever")
    private ContentRetriever contentRetriever;


    /**
     * 对ContentRetriever增强
     *
     * @return
     */
    @Bean("selfRetrievalAugmentor")
    public RetrievalAugmentor retrievalAugmentor() {
        return DefaultRetrievalAugmentor.builder()
                .contentRetriever(contentRetriever)
                .queryTransformer(new CompressingQueryTransformer(chatModel))
                .queryRouter(queryRouter)
                .build();
    }
}
