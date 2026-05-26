package com.example.springaiollama.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatController {

    @Autowired
    private OllamaChatModel ollamaChatModel;

    @GetMapping("/chat")
    public String chat(@RequestParam(value="message",defaultValue = "你是谁？") String message){

        String result = ollamaChatModel.call(message);

        return result;

    }

    @GetMapping("/streamChat")
    public Flux<String> streamChat(
            @RequestParam(value="message",defaultValue = "你是谁？") String message,
            HttpServletResponse resoponse
    ){
        //设置编码
        resoponse.setCharacterEncoding("UTF-8");

//        Flux<ChatResponse> stream1 = ollamaChatModel.stream(new Prompt(new UserMessage(message)));
//        Flux<String> result = stream1.map(resp -> resp.getResult().getOutput().getText());

        Flux<String> stream = ollamaChatModel.stream(message);

        return stream;

    }


    @GetMapping("/runtimeOptions")
    public String runtimeOptions(
            @RequestParam(value="message",defaultValue = "你是谁？") String message,
            @RequestParam(value="temp",required = false) Double temp
    ){
        Prompt prompt;
        if(temp != null){
            OllamaOptions build = OllamaOptions.builder()
                    .temperature(temp)
                    .build();

            prompt = new Prompt(message, build);

        }else{
            prompt = new Prompt(message);
        }

        ChatResponse call = ollamaChatModel.call(prompt);

        String result = call.getResult().getOutput().getText();
        return result;

    }



}
