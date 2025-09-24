package com.ai.tools;

import dev.langchain4j.agent.tool.Tool;

public class LolTool {

    @Tool( "返回lol今年的世界冠军")
    public String getChampion() {
        return "lpl";
    }
}
