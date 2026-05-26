package com.example.springairagwithadvisor.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class RagController {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private QuestionAnswerAdvisor questionAnswerAdvisor;
    @Autowired
    private RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;


    @GetMapping("/chat1")
    public String chat1(@RequestParam(value = "message") String message){
        String resp = chatClient.prompt()
                .user(message)
                .advisors(questionAnswerAdvisor)
                .call()
                .content();

        return resp;
    }
    @GetMapping("/chat2")
    public String chat2(@RequestParam(value = "message") String message){
        String resp = chatClient.prompt()
                .user(message)
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .content();

        return resp;
    }


}
