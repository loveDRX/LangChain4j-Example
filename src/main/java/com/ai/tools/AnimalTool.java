package com.ai.tools;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",streamingChatModel = "qwenMaxStream")
public interface AnimalTool {

    @UserMessage("你是一名动物学专家,熟悉各种动物,分析下面用户的问题,提供最佳答案,回答时用 '你好,我是AnimalE' 开头.问题是:{{it}}")
    @Tool("动物专家")
    String exeAnimalExpert(String question);

}
