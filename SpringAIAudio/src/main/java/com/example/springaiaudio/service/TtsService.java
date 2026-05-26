package com.example.springaiaudio.service;

import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.ai.openai.audio.speech.SpeechResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

@Service
public class TtsService {

    @Autowired
    private OpenAiAudioSpeechModel speechModel;

    @Value("${tts.audio-output-dir}")
    private String audioOutputDir;

    public String textToFile(String text) throws IOException {
        //准备生成语音的配置项
        OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
                .voice(OpenAiAudioApi.SpeechRequest.Voice.ALLOY)
                .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
                .speed(1.0f)
                .build();


        //准备 prompt
        SpeechPrompt speechPrompt = new SpeechPrompt(text, options);
        //生成语音
        SpeechResponse resp = speechModel.call(speechPrompt);

        System.out.println("resp:"+resp);

        //从反馈中获取音频并保存到文件
        byte[] audio = resp.getResult().getOutput();

        //写出文件的父路径
        File dir = new File(audioOutputDir);
        //写出 mp3 的文件
        File out = new File(dir, "tts-" + System.currentTimeMillis() + ".mp3");

        FileOutputStream fileOutputStream = new FileOutputStream(out);
        fileOutputStream.write(audio);

        //返回生成文件的完整路径
        return out.getAbsolutePath();
    }
}
