package com.ai.assistant;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream")
public interface HelloAssistant {

    @UserMessage("用户发送的内容是问候语或打招呼吗? Text: {{it}}")
    boolean isGreeting(String text);
}
