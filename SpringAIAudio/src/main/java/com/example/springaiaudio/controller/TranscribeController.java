package com.example.springaiaudio.controller;

import com.example.springaiaudio.service.TranscribeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class TranscribeController {

    @Value("${tts.audio-output-dir}")
    private String audioOutputDir;

    @Autowired
    TranscribeService transcribeService;

    @GetMapping("/transcribe")
    public ResponseEntity<Map<String,String>> transcribe(){

        HashMap<String, String> results = new HashMap<>();

        //找出目录下的mp3 文件
        File dir = new File(audioOutputDir);
        File[] files = dir.listFiles();
        for (File file : files) {
            String absolutePath = file.getAbsolutePath();
            String text = transcribeService.transcribe(absolutePath);
            results.put(absolutePath,text);
        }

        return ResponseEntity.ok(results);
    }






}
