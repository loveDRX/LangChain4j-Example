package com.ai.config.memory;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryConfig {

    @Resource(name = "chatMemoryStore")
    private ChatMemoryStore chatMemoryStore;

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return (mid->{
            return MessageWindowChatMemory.withMaxMessages(15);
        });
    }




    @Bean
    public ChatMemoryProvider chatMemoryProviderV2() {
        return (mid->{
            return MessageWindowChatMemory.builder()
                    .id(mid)
                    /**
                     * 持久化配置
                     */
                    .chatMemoryStore(chatMemoryStore)
                    .maxMessages(15)
                    .build();
        });
    }

}
