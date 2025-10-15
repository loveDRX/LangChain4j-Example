package com.ai.assistant.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface StyleScorer {
    @UserMessage("你是一个挑剔的评论者。对以下内容给出0.0到1.0的评分,故事取决于它和风格'{{style}}'的匹配程度。只返回分数，不返回其他内容")
    @Agent("根据故事与给定风格的契合程度来评分")
    double scoreStyle(@V("story") String story, @V("style") String style);
}
