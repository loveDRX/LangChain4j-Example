package com.ai.assistant;

import com.ai.bo.CatBO;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 接口的多种用法demo
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "qwenMax",streamingChatModel = "qwenMaxStream")
public interface Assistant {

    String chat(String userMessage);

    @SystemMessage(fromResource = "my-prompt-template.txt")
    String chatV2(String userMessage);

    @SystemMessage(fromResource = "my-prompt-template.txt")
    Flux<String> chatV3(String userMessage);

    @SystemMessage(fromResource = "my-prompt-template.txt")
    @UserMessage("每次回答都用收到开头:{{it}}")
    Flux<String> chatV4(String userMessage);

    @SystemMessage("你的名字是{{name}},是一个女性猫咪爱好者,熟悉猫的一切知识,只回答中文问题,非中文问题让用户重新输入中文")
    @UserMessage("每次回答都用收到开头:{{it}}")
    Flux<String> chatV5(@V("name") String name1, @V("it") String it1);

    /**
     * String的是LLM生成的输出返回，不进行任何处理/解析
     * Result<T>结构化输出支持的任何类型-在这种情况下，AI服务将在返回之前将LLM生成的输出解析为所需的类型
     * @param name1
     * @param it1
     * @return
     */
    @SystemMessage("你的名字是{{name}},是一个女性猫咪爱好者,熟悉猫的一切知识,只回答中文问题,非中文问题让用户重新输入中文")
    @UserMessage("每次回答都用收到开头:{{it}}")
    Result<List<String>> chatV6(@V("name") String name1, @V("it") String it1);

    @SystemMessage("你的名字是{{name}},是一个女性猫咪爱好者,熟悉猫的一切知识,只回答中文问题,非中文问题让用户重新输入中文")
    @UserMessage("{{it}}") //boolean无法解析收到
    boolean chatV7(@V("name") String name1, @V("it") String it1);

    @SystemMessage("你的名字是{{name}},是一个女性猫咪爱好者,熟悉猫的一切知识,只回答中文问题,非中文问题让用户重新输入中文")
    @UserMessage("{{it}}")
    CatBO chatV8(@V("name") String name1, @V("it") String it1);

    @SystemMessage("你的名字是{{name}},是一个女性猫咪爱好者,熟悉猫的一切知识,只回答中文问题,非中文问题让用户重新输入中文")
    @UserMessage("{{it}}")
    Result<CatBO> chatV9(@V("name") String name1, @V("it") String it1);

    /**
     * 通用,贴合实际(langchain4j只有部分能配置,还是UserMessage限定比较实用)
     * 什么时候用流,什么时候用json,需要思考对应场景
     * @param name1
     * @param it1
     * @return
     */
    @SystemMessage("你的名字是{{name}},是一个女性猫咪爱好者,熟悉猫的一切知识,只回答中文问题,非中文问题让用户重新输入中文")
    @UserMessage("将回答转为json格式:{{it}}")
    String chatV10(@V("name") String name1, @V("it") String it1);

    String answerQuestion(@UserMessage String question, @V("context") String context);
}