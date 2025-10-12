package com.ai.config.rag;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.aggregator.ContentAggregator;
import dev.langchain4j.rag.content.injector.ContentInjector;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.rag.query.transformer.QueryTransformer;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 增强知识库配置,比较复杂
 */
@Configuration
public class RetrievalAugmentorConfig {

    @Resource(name = "qwenMax")
    private ChatModel chatModel;


    /**
     * RetrievalAugmentor由很多小组件组成，结构参见官网图：</br>
     * <img src="https://docs.langchain4j.dev/assets/images/advanced-rag-fb84283d02470b835ff2f4913f08fdbf.png"></img>
     *
     * @return retrievalAugmentor 检索增强器
     */
    @Bean
    public RetrievalAugmentor retrievalAugmentor(QueryRouter queryRouter,
                                                 QueryTransformer queryTransformer,
                                                 ContentAggregator contentAggregator,
                                                 ContentInjector contentInjector) {
        return DefaultRetrievalAugmentor.builder()
//                .contentRetriever(contentRetriever) queryRouter已经设置过
                .queryTransformer(queryTransformer)
                .queryRouter(queryRouter)
                .contentAggregator(contentAggregator)
                .contentInjector(contentInjector)
                .build();
    }
}
