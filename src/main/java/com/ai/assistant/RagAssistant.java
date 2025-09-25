package com.ai.assistant;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream",contentRetriever = "selfContentRetriever")
public interface RagAssistant {

    /**
     * @param userMessage
     * @return
     */
    String chat(String userMessage);
}
