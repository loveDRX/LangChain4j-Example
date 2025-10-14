package com.ai.controller;

import com.ai.assistant.agent.AudienceEditor;
import com.ai.assistant.agent.CreativeWriter;
import com.ai.assistant.agent.StyleEditor;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 智能体
 */
@RestController
@RequestMapping("/agent")
public class AgentController {
    @Resource(name = "qwen")
    private ChatModel chatModel;

    @RequestMapping("/chat")
    public String chat(String message) {
        // 创建智能体
        CreativeWriter creativeWriter = AgenticServices
                .agentBuilder(CreativeWriter.class)
                .chatModel(chatModel)
                .outputName("story")
                .build();


        AudienceEditor audienceEditor = AgenticServices
                .agentBuilder(AudienceEditor.class)
                .chatModel(chatModel)
                .outputName("story")
                .build();

        StyleEditor styleEditor = AgenticServices
                .agentBuilder(StyleEditor.class)
                .chatModel(chatModel)
                .outputName("story")
                .build();

        UntypedAgent novelCreator = AgenticServices
                .sequenceBuilder()
                .subAgents(creativeWriter, audienceEditor, styleEditor)
                .outputName("story")
                .build();

        Map<String, Object> input = Map.of(
                "topic", message,
                "style", "悲惨",
                "audience", "中年女性"
        );

        String story = (String) novelCreator.invoke(input);
        return story;
    }
}
