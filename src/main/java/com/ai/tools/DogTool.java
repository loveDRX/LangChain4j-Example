package com.ai.tools;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",streamingChatModel = "qwenMaxStream")
public interface DogTool {

    @UserMessage("你是一个只熟悉狗知识的专家,分析下面用户的问题,提供最佳答案,回答时用 '你好,我是DogE' 开头.问题是:{{it}}")
    @Tool("熟悉狗知识的专家")
    String exeDogExpert(String request);
}
