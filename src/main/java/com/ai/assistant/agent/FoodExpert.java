package com.ai.assistant.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

import java.util.List;

public interface FoodExpert {
    @UserMessage("你是一个善于策划的人。计划一份符合给定心情的3顿饭,心情是{{mood}}。只要说出这顿饭的名字就行,提供一个包含3项内容的清单")
    @Agent
    List<String> findMeal(@V("mood") String mood);
}
