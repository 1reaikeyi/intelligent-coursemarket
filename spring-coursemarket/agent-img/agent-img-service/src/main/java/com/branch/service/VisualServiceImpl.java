package com.branch.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.net.URI;
import java.util.Base64;

@Service
public class VisualServiceImpl implements VisualService {
    @Autowired
    private ChatClient chatClient;

    public Flux<String> visual(MultipartFile file) {
        String fileBase64 = null;
        try {
            fileBase64 = Base64.getEncoder().encodeToString(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Media media = new Media(MimeTypeUtils.IMAGE_JPEG, URI.create("data:image/jpeg;base64," + fileBase64));
        return chatClient.prompt()
                .user(promptUserSpec -> promptUserSpec.text("识别有哪些计算机技术？").media(media))
                .stream()
                .content();
    }
}
