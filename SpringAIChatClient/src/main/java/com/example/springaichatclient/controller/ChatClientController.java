package com.example.springaichatclient.controller;


import com.example.springaichatclient.pojo.Student;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class ChatClientController {

    private final ChatClient chatClient;

    public ChatClientController(ChatClient.Builder builder){
        this.chatClient =builder.defaultSystem("你是一个聊天助手，名字叫做小智").build();
    }

    @GetMapping("/chat")
    //对话
    public String chat(@RequestParam("message") String message){

        String reply = chatClient.prompt("如果用户让你讲故事，只能讲解神话故事，不能讲解其他类型的故事")
                .user(message)
                .call()
                .content();

        return reply;

    }
    @GetMapping("/chatResp")
    //对话
    public ChatResponse chatResp(@RequestParam("message") String message){

        ChatResponse chatResponse = chatClient.prompt("如果用户让你讲故事，只能讲解神话故事，不能讲解其他类型的故事")
                .user(message)
                .call()
                .chatResponse();

        return chatResponse;

    }
    @GetMapping("/chatStream")
    //对话
    public Flux<String> chatStream(
            @RequestParam("message") String message,
            HttpServletResponse response
    ){

        //设置编码
        response.setCharacterEncoding("UTF-8");

        Flux<String> content = chatClient.prompt("如果用户让你讲故事，只能讲解神话故事，不能讲解其他类型的故事")
                .user(message)
                .stream()
                .content();

        return content;

    }


    @GetMapping("/getOneStudent")
    //对话
    public Student getOneStudent(){

        Student result = chatClient.prompt("严格按照用户要求返回数据")
                .user("生成一个Student对象，输出单个JSON格式对象：字段有id(Long),name(String),age(Integer)")
                .call()
                .entity(Student.class);

        return result;
    }


    @GetMapping("/getStudentList")
    //对话
    public List<Student> getStudentList(){

        List<Student> list = chatClient.prompt("严格按照用户要求返回数据")
                .user("生成3个Student对象，每个对应单个JSON格式对象：字段有id(Long),name(String),age(Integer)")
                .call()
                .entity(new ParameterizedTypeReference<List<Student>>() {});

        return list;
    }







}
