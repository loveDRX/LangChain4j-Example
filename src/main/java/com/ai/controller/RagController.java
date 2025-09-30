package com.ai.controller;

import com.ai.assistant.EasyRagAssistant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("rag")
public class RagController {

    @Autowired
    private EasyRagAssistant easyRagAssistant;

    /**
     * 带知识库的聊天
     * @param prompt
     * @return
     */
    @GetMapping("easy")
    public String easy(@RequestParam String prompt) {
        String chat = easyRagAssistant.chat(prompt);
        return chat;
    }
}
