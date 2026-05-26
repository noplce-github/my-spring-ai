package com.example.springaiaudio.service;

import org.springframework.ai.audio.transcription.AudioTranscriptionOptions;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class TranscribeService {
    //音频转文字的模型对象
    @Autowired
    private OpenAiAudioTranscriptionModel transcriptionModel;
    public String transcribe(String fileFullPath) {
        File file = new File(fileFullPath);

        FileSystemResource resource = new FileSystemResource(file);

        OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions.builder()
                .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT)
                .language("zh")
                .temperature(0f)
                .build();

        AudioTranscriptionPrompt audioTranscriptionPrompt = new AudioTranscriptionPrompt(resource, options);

        AudioTranscriptionResponse resp = transcriptionModel.call(audioTranscriptionPrompt);

        System.out.println("resp:>>>>"+resp.toString());

//        return resp.getResult().getOutput();

        return resp.getResults().get(0).getOutput();

    }
}
