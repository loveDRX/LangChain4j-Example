package com.ai.controller;

import com.ai.assistant.RagAssistant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("rag")
public class RagController {

    @Autowired
    private RagAssistant ragAssistant;

    /**
     * 带easy知识库的聊天
     * @param prompt
     * @return
     */
    @GetMapping("easy")
    public String easy(@RequestParam String prompt) {
        String chat = ragAssistant.chat(prompt);
        return chat;
    }
}
