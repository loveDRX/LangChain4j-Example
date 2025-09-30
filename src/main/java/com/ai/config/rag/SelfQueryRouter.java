package com.ai.config.rag;

import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.rag.query.router.QueryRouter;

import java.util.Collection;
import java.util.List;

/**
 * 自定义路由
 */
//@Component
public class SelfQueryRouter implements QueryRouter {
    @Override
    public Collection<ContentRetriever> route(Query query) {
        return List.of();
    }
}
