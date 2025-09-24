package com.ai.assistant;

import com.ai.enums.Sentiment;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * 情绪分析
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream")
public interface SentimentAssistant {

    @UserMessage("从{{it}}分析情绪")
    Sentiment analyzeSentimentOf(String text);

    @UserMessage("{{it}}有积极的情绪吗?")
    boolean isPositive(String text);
}
