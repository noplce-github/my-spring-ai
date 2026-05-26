package com.example.springaichatmemoryinmemory.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Consumer;

@RestController
@RequestMapping("/ai")
public class ChatMemoryContorller {

    @Autowired
    private ChatClient chatClient;

    @GetMapping("/chatMemory")
    public String chatMemory(
            @RequestParam(value="cid") String conversationID,
            @RequestParam(value="message",defaultValue = "你是谁？") String message
    ){
        String result = chatClient.prompt()
                .user(message)
                //加入聊天的会话
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationID))
                .call()
                .content();


        return result;
    }


}
