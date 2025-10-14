package com.ai.assistant.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface StyleEditor {

    @UserMessage("你是一个专业的编辑。分析并重写下面的故事，以更好地符合和更连贯的{{style}}风格。" +
            "只返回故事，不返回其他内容。故事为:{{story}}。")
    @Agent("编辑一个故事，以更好地适应给定的风格")
    String editStory(@V("story") String story, @V("style") String style);
}
