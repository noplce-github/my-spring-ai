package com.example.springaistdiomcpclient.config;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class Config {
    /**
     * SyncMcpToolCallbackProvider:自动集成MCP Server 暴露的工具到ChatClient ，可以使LLM使用工具
     * @param mcpClients
     * @return
     */
    @Bean
    public SyncMcpToolCallbackProvider toolCallbackProvider(List<McpSyncClient> mcpClients){
        return new SyncMcpToolCallbackProvider(mcpClients);

    }

    @Bean
    public ChatClient chatClient(ChatModel chatModel,SyncMcpToolCallbackProvider toolCallbackProvider){

        ChatClient client = ChatClient.builder(chatModel)
                .defaultSystem("你是一个非常有帮助的助手，可以调用工具来回答用户问题")
                .defaultToolCallbacks(toolCallbackProvider) //配置工具回调，让LLM 能调用外部工具
                .build();
        return client;

    }
}
