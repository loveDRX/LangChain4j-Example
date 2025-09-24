package com.ai.controller.lowApi;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 低阶api-记忆会话
 */
@RequestMapping("memory")
@RestController
public class MemoryController {

    @Resource(name = "qwenMax")
    private ChatModel chatModel;

    MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder().id("aa").maxMessages(10).build();

    @GetMapping("chat1")
    public String chat1(@RequestParam String id, @RequestParam String prompt) {
        UserMessage userMessage = UserMessage.userMessage(prompt);
        chatMemory.add(userMessage);
        ChatResponse chat = chatModel.chat(chatMemory.messages());
        AiMessage aiMessage = chat.aiMessage();
        chatMemory.add(aiMessage);
        System.out.println(chat);
        return "hello world";
    }
}
