package com.ai.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream",retrievalAugmentor = "selfRetrievalAugmentor")
public interface CoreRagAssistant {

    String chatWithMemory(@MemoryId String id, @UserMessage String text);
}
