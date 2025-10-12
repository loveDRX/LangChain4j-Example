package com.ai.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * 高级rag-demo
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream",retrievalAugmentor = "retrievalAugmentor")
public interface CoreRagAssistant {

    @SystemMessage("""
        你是一个专业的文档分析助手。请基于提供的上下文信息回答问题。
        如果上下文信息不足，请如实告知用户。
        请保持回答准确、专业且有帮助。
        """)
    String answerQuestion( String context);
}
