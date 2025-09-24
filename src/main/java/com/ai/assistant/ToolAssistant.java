package com.ai.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",
        streamingChatModel = "qwenMaxStream",tools = {"dogTool", "animalTool"})
public interface ToolAssistant {

    @SystemMessage(fromResource = "my-prompt-template.txt")
    @UserMessage("理解用户的问题并进行分类,如果是狗或者别的动物知识," +
            "将请求原样转发给作为工具提供的相应专家,最后返回从专家那里得到的不加任何修改的答案." +
            " 用户的问题: {{it}}")
    String chatWithTool(String text);
}
