package com.ai.controller.highApi;

import cn.hutool.core.collection.ListUtil;
import com.ai.assistant.*;
import com.ai.bo.CatBO;
import com.ai.enums.Sentiment;
import com.ai.tools.DateTool;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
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
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

/**
 * highApi-demo
 */
@RequestMapping("assistantChat")
@RestController
public class AssistantChatController {

    @Resource(name = "qwenMax")
    private ChatModel chatModel;
    @Resource(name = "qwenWanxV1")
    private ImageModel imageModel;

    @Autowired
    private Assistant assistant;
    @Autowired
    private HelloAssistant helloAssistant;
    @Autowired
    private ToolAssistant toolAssistant;
    @Autowired
    private MemoryAssistant memoryAssistant;
    @Autowired
    private SentimentAssistant sentimentAssistant;

    @GetMapping("prompt")
    public String prompt(@RequestParam String prompt) {
        Assistant assistant = AiServices.create(Assistant.class, chatModel);
        String chat = assistant.chat(prompt);
        return chat;
    }

    @GetMapping("prompt2")
    public String prompt2(@RequestParam String prompt) {
        String chat = assistant.chatV2(prompt);
        return chat;
    }

    @GetMapping("prompt4")
    public Flux<String> prompt4(@RequestParam String prompt) {
        Flux<String> stringFlux = assistant.chatV3(prompt);
        return stringFlux;
    }

    @GetMapping("chatV4")
    public Flux<String> chatV4(@RequestParam String prompt) {
        Flux<String> stringFlux = assistant.chatV4(prompt);
        return stringFlux;
    }

    @GetMapping("chatV5")
    public Flux<String> chatV5(@RequestParam String name, @RequestParam String prompt) {
        Flux<String> stringFlux = assistant.chatV5(name, prompt);
        return stringFlux;
    }

    /**
     * 泛型返回-list
     *
     * @param name
     * @param prompt
     */
    @GetMapping("chatV6")
    public void chatV6(@RequestParam String name, @RequestParam String prompt) {
        Result<List<String>> listResult = assistant.chatV6(name, prompt);
        //无法打印 listResult 改为jackson
        System.out.println(JSONObject.toJSONString(listResult));
    }

    @GetMapping("chatV7")
    public void chatV7(@RequestParam String name, @RequestParam String prompt) {
        boolean b = assistant.chatV7(name, prompt);
        System.out.println(JSONObject.toJSONString(b));
    }

    @GetMapping("chatV8")
    public void chatV8(@RequestParam String name, @RequestParam String prompt) {
        CatBO cat = assistant.chatV8(name, prompt);
        System.out.println(JSONObject.toJSONString(cat));
    }

    @GetMapping("chatV9")
    public void chatV9(@RequestParam String name, @RequestParam String prompt) {
        Result<CatBO> catBOResult = assistant.chatV9(name, prompt);
        System.out.println(JSONObject.toJSONString(catBOResult));
    }

    @GetMapping("chatV10")
    public void chatV10(@RequestParam String name, @RequestParam String prompt) {
        String s = assistant.chatV10(name, prompt);
        JSONObject jsonObject = JSON.parseObject(s);
        System.out.println(jsonObject.toJSONString());
    }


    /**
     * 多次调用ai服务,将其分解为更小的部分
     *
     * @param prompt
     */
    @GetMapping("chatMany")
    public String chatMany(@RequestParam String prompt) {
        boolean greeting = helloAssistant.isGreeting(prompt);
        if (greeting) {
            return "欢迎使用智能ai助手,很高兴见到你!";
        }
        return assistant.chat(prompt);
    }

    /**
     * 带工具的回答
     *
     * @param prompt
     */
    @GetMapping("chatWithTool")
    public String chatWithTool(@RequestParam String prompt) {
        return toolAssistant.chatWithTool(prompt);
    }

    /**
     * 带记忆的回答
     *
     */
    @GetMapping("chatWithMemory")
    public String chatWithMemory(@RequestParam String id,@RequestParam String prompt) {
        return memoryAssistant.chatWithMemory(id,prompt);
    }

    /**
     * 区分情绪
     *
     */
    @GetMapping("analyzeSentimentOf")
    public String analyzeSentimentOf(@RequestParam String prompt) {
        Sentiment sentiment = sentimentAssistant.analyzeSentimentOf(prompt);
        boolean positive = sentimentAssistant.isPositive(prompt);
        System.out.println( positive);
        return sentiment.toString();
    }



    /**
     * tool方法-无返回值
     *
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
     * 图片理解1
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
     * 图片理解2
     *
     */
//    @PostMapping("imageUnderstand2")
//    public void imageUnderstand2() {
//        UserMessage userMessage = UserMessage.from(
//                TextContent.from("请为我简单的描述下这张图片"),
//                ImageContent.from("")
//        );
//
//        imageModel.generate(userMessage)
//    }


    /**
     * 生成图片
     */
    @GetMapping("genImage")
    public void genImage() {
        Response<Image> imageResponse = imageModel.generate("生成一张美女图片");
        System.out.println(imageResponse);


    }

}
