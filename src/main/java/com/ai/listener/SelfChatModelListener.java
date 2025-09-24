package com.ai.listener;

import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
public class SelfChatModelListener implements ChatModelListener {
    @Override
    public void onError(ChatModelErrorContext errorContext) {
        log.error("onError");
    }

    @Override
    public void onResponse(ChatModelResponseContext responseContext) {
       log.info("onResponse");
    }

    @Override
    public void onRequest(ChatModelRequestContext requestContext) {
       log.info("onRequest");
    }
}
