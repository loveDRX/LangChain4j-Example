package com.ai.assistant;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * easy rag
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream",contentRetriever = "contentRetriever")
public interface EasyRagAssistant {

    /**
     * 这种方式能自动将用户的问题转为向量后查询返回,但是有时需要判断知识库的返回?
     * @param userMessage
     * @return
     */
    String chat(String userMessage);
}
