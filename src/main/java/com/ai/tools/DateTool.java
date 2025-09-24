package com.ai.tools;

import dev.langchain4j.agent.tool.Tool;

import java.time.LocalDateTime;

public class DateTool {

    @Tool( "返回当前的日期时间")
    public String getDate() {
        String string = LocalDateTime.now().toString();
        System.out.println(string);
        return string;
    }
}
