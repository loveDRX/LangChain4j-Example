package com.ai.controller.lowApi;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.ArrayList;

/**
 * 使用浏览器测试流式输出,apifox有失效得情况
 */
@Slf4j
@RequestMapping("stream")
@RestController
public class StreamController {

    @Resource(name = "deepseekV25")
    private StreamingChatModel streamingChatModel;
    @Resource(name = "deepseekV3")
    private StreamingChatModel streamingChatModelDeepseekV3;

    /**
     * 未流式返回
     * @param prompt
     * @return
     */
    @GetMapping("chat1")
    public ResponseBodyEmitter chat1(@RequestParam String prompt) {
        ResponseBodyEmitter emitter = new ResponseBodyEmitter(60_000L);
        streamingChatModel.chat(prompt, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String s) {
                System.out.println("正在处理"+s);
                try {
                    emitter.send(s);
                } catch (IOException e) {
                    emitter.completeWithError(e);
                }
            }

            @Override
            public void onCompleteResponse(ChatResponse chatResponse) {
                System.out.println("已完成"+chatResponse);
                emitter.complete();
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("报错");
            }
        });
        return emitter;
    }

    /**
     * 流能返回,但是数据自动换行了-apifox
     * @param prompt
     * @return
     */
    @GetMapping("chat2")
    public SseEmitter chat2(@RequestParam String prompt) {
        SseEmitter  emitter = new SseEmitter (60_000L);
        streamingChatModel.chat(prompt, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String s) {
                System.out.println("正在处理"+s);
                try {
                    emitter.send( s);
                } catch (IOException e) {
                    emitter.completeWithError(e);
                }
            }

            @Override
            public void onCompleteResponse(ChatResponse chatResponse) {
                System.out.println("已完成"+chatResponse);
                emitter.complete();
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("报错");
            }
        });
        return emitter;
    }

    /**
     * 可以流式返回
     * 乱码使用, produces = "text/stream;charset=utf-8" 或参考  application.yml
     * @param prompt
     * @return
     */
    @GetMapping(value = "/chat3")
    public Flux<String> stream(@RequestParam("prompt") String prompt) {

        return Flux.create(sink -> {
            streamingChatModel.chat(prompt, new StreamingChatResponseHandler() {
                @Override
                public void onPartialResponse(String partialResponse) {
                    log.info("onPartialResponse:{}", partialResponse);
                    sink.next(partialResponse);
                }

                @Override
                public void onCompleteResponse(ChatResponse completeResponse) {
                    log.info("complete:{}", completeResponse);
                    sink.complete();
                }

                @Override
                public void onError(Throwable error) {
                    sink.error(error);
                }
            });

        });
    }

    /**
     * 设定角色
     * @param prompt
     * @return
     */
    @GetMapping(value = "/chat4")
    public Flux<String> chat4(@RequestParam("prompt") String prompt) {
        ArrayList<ChatMessage> chatMessages = new ArrayList<>();
        chatMessages.add(SystemMessage.systemMessage("你的名字叫小米,只接受美食方面相关的知识,别的都拒绝回答"));
        chatMessages.add(UserMessage.userMessage("请以搞笑的语气回答下面的问题:{{it}}",prompt));
        return Flux.create(sink -> {
            streamingChatModelDeepseekV3.chat(chatMessages, new StreamingChatResponseHandler() {
                @Override
                public void onPartialResponse(String partialResponse) {
                    sink.next(partialResponse);
                }

                @Override
                public void onCompleteResponse(ChatResponse completeResponse) {
                    sink.complete();
                }

                @Override
                public void onError(Throwable error) {
                    sink.error(error);
                }
            });

        });
    }
}
