package com.example.springaitoolcalling.controller;

import com.example.springaitoolcalling.MyTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class ToolUseController {

    private ChatClient chatClient;

    public ToolUseController(ChatModel chatModel, MyTools tools){
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("你是一个非常有帮助的助手，可以使用工具回复用户的问题")
                .defaultTools(tools)
                .build();

    }

    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message){
        String content = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return content;

    }

}
