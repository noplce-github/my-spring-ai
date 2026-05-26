package com.example.springaiaudio.controller;

import com.example.springaiaudio.service.TtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class TtsController {

    @Autowired
    private TtsService ttsService;

    @GetMapping("/tts")
    public ResponseEntity<String> tts(@RequestParam("text") String text){

        try{
            String filePath= ttsService.textToFile(text);

            return ResponseEntity.ok("文本转语音完成，文件保存路径："+filePath);
        }catch(Exception e){
            return ResponseEntity.status(500).body("文本转换失败："+e.getMessage());
        }



    }
}
