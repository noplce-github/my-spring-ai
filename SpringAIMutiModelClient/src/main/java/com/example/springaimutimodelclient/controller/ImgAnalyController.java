package com.example.springaimutimodelclient.controller;

import com.example.springaimutimodelclient.pojo.IdCardInfo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Consumer;

@RestController
@RequestMapping("/ai")
public class ImgAnalyController {

    private ChatClient zhipuAIChatClient;

    public ImgAnalyController(
            @Qualifier("zhipuAIChatClient") ChatClient zhipuAIChatClient
    ){
        this.zhipuAIChatClient = zhipuAIChatClient;
    }


    @GetMapping("/imgAnaly")
    public String imgAnalyze(){
        ClassPathResource resource = new ClassPathResource("img.png");

        String result = zhipuAIChatClient.prompt("你是一个图像识别的高手，可以对用户关于图片识别问题进行精准回复")
                .user(c -> c.text("请对图片进行描述")
                        .media(MediaType.IMAGE_PNG, resource))
                .call()
                .content();

        return result;
    }

    @GetMapping("/idCardAnaly")
    public IdCardInfo idCardAnaly(){
        ClassPathResource resource = new ClassPathResource("身份证.jpg");

        IdCardInfo idCardInfo = zhipuAIChatClient.prompt("你是一个图像识别的高手，可以对用户关于图片识别问题进行精准回复" +
                        ",以json格式输出识别到的身份证中姓名(name)、性别(sex)、民族(nation)、" +
                        "出生日期(birth)、住址（address）、身份证号（idNo）")
                .user(c -> c.text("请对图片进行描述")
                        .media(MediaType.IMAGE_JPEG, resource))
                .call()
                .entity(IdCardInfo.class);

        return idCardInfo;
    }

}
