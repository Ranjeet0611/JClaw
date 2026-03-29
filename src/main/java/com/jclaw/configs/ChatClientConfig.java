package com.jclaw.configs;

import com.jclaw.memory.MemoryTool;
import org.springaicommunity.agent.tools.FileSystemTools;
import org.springaicommunity.agent.tools.ShellTools;
import org.springaicommunity.agent.tools.SmartWebFetchTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class ChatClientConfig {
    private String filePath = "/Users/ranjeetsingh/Documents/projects/personal-projects/jclaw/Agent.md";

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, MemoryTool memoryTool) throws IOException {
        Path path = Paths.get(filePath);
        String systemPrompt = new String(Files.readAllBytes(path));
        return builder
                .defaultSystem(systemPrompt).
                defaultTools(memoryTool,
                        SmartWebFetchTool.builder(builder.clone().build()).maxContentLength(500).build(),
                        FileSystemTools.builder().build()).build();
    }
}
