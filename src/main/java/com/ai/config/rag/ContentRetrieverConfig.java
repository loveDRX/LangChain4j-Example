package com.ai.config.rag;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.content.retriever.WebSearchContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.web.search.WebSearchEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 内容寻回
 * langchain4j每个组件都有多个实现,包括自定义扩展实现.这里只是使用了一个示例
 */
@Configuration
public class ContentRetrieverConfig {

    @Bean
    @Primary
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        //构造检索
        return EmbeddingStoreContentRetriever.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                //最大返回数量，可以理解为 limit 10
                .maxResults(10)
                //最小匹配分数，可以理解为 where score >= 0.5
                .minScore(0.50)
                .build();
    }

    /**
     *
     * 基于联网搜索的内容检索器
     * @param webSearchEngine 联网搜索引擎
     * @return webSearchContentRetriever 基于联网搜索的内容检索器
     */
//    @Bean
    public ContentRetriever webSearchContentRetriever(WebSearchEngine webSearchEngine) {
        return WebSearchContentRetriever.builder()
                .webSearchEngine(webSearchEngine)
                //最大查询数量
                .maxResults(5)
                .build();
    }
}
