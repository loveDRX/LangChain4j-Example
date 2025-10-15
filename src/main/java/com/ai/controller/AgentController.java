package com.ai.controller;

import com.ai.assistant.agent.*;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 智能体
 */
@RestController
@RequestMapping("/agent")
public class AgentController {
    @Resource(name = "qwen")
    private ChatModel chatModel;

    /**
     * 顺序流
     * @param message
     * @return
     */
    @RequestMapping("/sequential ")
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

    /**
     * 循环工作流程
     * @param message
     * @return
     */
    @RequestMapping("/loop")
    public String loop(String message) {
        CreativeWriter creativeWriter = AgenticServices
                .agentBuilder(CreativeWriter.class)
                .chatModel(chatModel)
                .outputName("story")
                //日志
                .beforeAgentInvocation(request -> System.out.println("CreativeWriter执行前: " + request.inputs()))
                .afterAgentInvocation(response -> System.out.println("CreativeWriter执行后: " + response.output()))
                .build();

        StyleEditor styleEditor = AgenticServices
                .agentBuilder(StyleEditor.class)
                .chatModel(chatModel)
                .outputName("story")
                .beforeAgentInvocation(request -> System.out.println("StyleEditor 执行前: " + request.inputs()))
                .afterAgentInvocation(response -> System.out.println("StyleEditor 执行后: " + response.output()))
                .build();

        StyleScorer styleScorer = AgenticServices
                .agentBuilder(StyleScorer.class)
                .chatModel(chatModel)
                .outputName("score")
                .beforeAgentInvocation(request -> System.out.println("StyleScorer 执行前: " + request.inputs()))
                .afterAgentInvocation(response -> System.out.println("StyleScorer 执行后: " + response.output()))
                .build();

        UntypedAgent styleReviewLoop = AgenticServices
                .loopBuilder()
                //注意此处顺序
                .subAgents(creativeWriter, styleEditor,styleScorer)
                .maxIterations(2)
                .exitCondition( agenticScope -> agenticScope.readState("score", 0.0) >= 0.1)
                .build();

        Map<String, Object> input = Map.of(
                "topic", message,
                "style", "幽默风格"
        );

        Object story =  styleReviewLoop.invoke(input);
        return story.toString();
    }


    /**
     * 并行工作流程
     * @param message
     * @return
     */
    @RequestMapping("/parallel")
    public Object parallel(String message) {
        FoodExpert foodExpert = AgenticServices
                .agentBuilder(FoodExpert.class)
                .chatModel(chatModel)
                .outputName("meals")
                .build();

        MovieExpert movieExpert = AgenticServices
                .agentBuilder(MovieExpert.class)
                .chatModel(chatModel)
                .outputName("movies")
                .build();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        UntypedAgent agent = AgenticServices
                .parallelBuilder()
                .subAgents(foodExpert, movieExpert)
                .executor(executorService)
                .outputName("plans")
                .output(agenticScope -> {
                    List<String> movies = agenticScope.readState("movies", List.of());
                    List<String> meals = agenticScope.readState("meals", List.of());

                    List<String> moviesAndMeals = new ArrayList<>();
                    for (int i = 0; i < movies.size(); i++) {
                        if (i >= meals.size()) {
                            break;
                        }
                        moviesAndMeals.add(movies.get(i) + ":" + meals.get(i));
                    }
                    return moviesAndMeals;
                })
                .build();

        Map<String, Object> input = Map.of(
                "mood", message
        );
        Object invoke = agent.invoke(input);
        executorService.shutdown();
        return invoke;
    }

}
