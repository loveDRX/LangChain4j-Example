package com.ai.controller.lowApi;

import cn.hutool.core.collection.ListUtil;
import com.ai.service.AiService;
import com.ai.tools.DateTool;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.agent.tool.ToolSpecifications;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.data.message.*;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.image.ImageModel;
import dev.langchain4j.model.output.Response;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

/**
 * 普通聊天
 */
@RequestMapping("chat")
@RestController
public class ChatController {

    @Resource(name = "qwenMax")
    private ChatModel chatModel;
    @Resource(name = "qwenWanxV1")
    private ImageModel imageModel;
    @Autowired
    private AiService aiService;

    @GetMapping("prompt")
    public String chat(@RequestParam String prompt) {
        String chat = chatModel.chat(prompt);
        return chat;
    }

    @GetMapping("prompt2")
    public String chat2(@RequestParam String prompt) {
        String chat = aiService.chat(prompt);
        return chat;
    }

    /**
     *
     * tool方法-无返回值
     * @param prompt
     * @return
     */
    @GetMapping("prompt3")
    public String prompt3(@RequestParam String prompt) {
        UserMessage userMessage = UserMessage.from(prompt);
        List<ToolSpecification> toolSpecifications = ToolSpecifications.toolSpecificationsFrom(DateTool.class);
        ChatRequest chatRequest = ChatRequest.builder().messages(userMessage)
                .toolSpecifications(toolSpecifications).build();
        ChatResponse chat = chatModel.chat(chatRequest);
        System.out.println(chat);
        //ChatResponse { aiMessage = AiMessage { text = null, thinking = null, toolExecutionRequests = [ToolExecutionRequest { id = "call_47ea6f7efd7a4165a7741c", name = "getDate", arguments = "{}" }], attributes = {} }, metadata = QwenChatResponseMetadata{id="b3db225f-eea3-4796-837e-1095b9d9bbfd", modelName="qwen-max", tokenUsage=TokenUsage { inputTokenCount = 134, outputTokenCount = 14, totalTokenCount = 148 }, finishReason=TOOL_EXECUTION, searchInfo=SearchInfo[searchResults=[]], reasoningContent=null} }
        AiMessage aiMessage = chat.aiMessage();
        /**
         * 如果您想将工具执行的结果发送回LLM，则需要创建一个ToolExecutionResultMessage（每个ToolExecutionRequest一个），并将其与之前的所有消息一起发送沿着：
         */
        String text = aiMessage.text();
        for (ToolExecutionRequest toolExecutionRequest : aiMessage.toolExecutionRequests()) {
            //text为空,无法下一步
            ToolExecutionResultMessage toolExecutionResultMessage = ToolExecutionResultMessage.from(toolExecutionRequest, text);
            ChatRequest request2 = ChatRequest.builder()
                    .messages(ListUtil.of(userMessage, aiMessage, toolExecutionResultMessage))
                    .toolSpecifications(toolSpecifications)
                    .build();
            ChatResponse response2 = chatModel.chat(request2);
            System.out.println(response2);
        }

        return "";
    }

    /**
     * 图片理解
     *
     * @param file
     */
    @PostMapping("imageUnderstand")
    public void imageUnderstand(@RequestParam MultipartFile file) {
        byte[] fileBytes = null;
        try {
            fileBytes = file.getBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String encode = Base64.getEncoder().encodeToString(fileBytes);
        UserMessage userMessage = UserMessage.from(
                TextContent.from("请为我简单的描述下这张图片"),
                ImageContent.from(encode, "image/jpg")
        );
        ChatResponse chatResponse = chatModel.chat(userMessage);
        System.out.println(chatResponse.aiMessage().text());
    }


    /**
     * 生成图片
      */
    @GetMapping("genImage")
    public void genImage() {
        Response<Image> imageResponse = imageModel.generate("生成一张美女图片");
        System.out.println(imageResponse);


    }

}
