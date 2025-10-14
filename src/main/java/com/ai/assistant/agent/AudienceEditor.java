package com.ai.assistant.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface AudienceEditor {

    @UserMessage("你是一个专业的编辑。分析并重写下面的故事，使之更连贯目标受众为{{audience}}。" +
            "只返回故事，不返回其他内容。故事是:{{story}}。")
    @Agent("编辑一个故事，以更好地适应特定的观众")
    String editStory(@V("story") String story, @V("audience") String audience);
}
