package com.example.springaimutimodelclient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class MultiModelController {

    private ChatClient deepSeekChatClient;
    private ChatClient zhipuAIChatClient;

    public MultiModelController(
            @Qualifier("deepSeekChatClient") ChatClient deepSeekChatClient,
            @Qualifier("zhipuAIChatClient") ChatClient zhipuAIChatClient
    ){
        this.deepSeekChatClient = deepSeekChatClient;
        this.zhipuAIChatClient = zhipuAIChatClient;
    }

    @GetMapping("/deepseek")
    public String chatWithDeepseek(@RequestParam("message") String message){
        String result = deepSeekChatClient.prompt()
                .user(message)
                .call()
                .content();

        return result;
    }


    @GetMapping("/zhipu")
    public String zhipu(@RequestParam("message") String message){
        String result = zhipuAIChatClient.prompt()
                .user(message)
                .call()
                .content();

        return result;
    }





}
