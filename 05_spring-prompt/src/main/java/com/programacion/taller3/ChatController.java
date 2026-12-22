package com.programacion.taller3;

import com.programacion.taller3.rest.ChatRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    final ChatClient chatClient;

    @Value("classpath:/prompt/system-prompt.st")
    Resource systemPrompt;

    @Value("classpath:/prompt/user-prompts.st")
    Resource userPrompt;

    public ChatController(ChatClient.Builder chatClient) {

        this.chatClient = chatClient
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest mensaje){

        return chatClient.prompt()
                .system(systemSpec ->
                        systemSpec.text(systemPrompt))
                .user(promptUserSpec ->
                        promptUserSpec.text(userPrompt)
                                .param("pregunta", mensaje.message()))
                .call().content();
    }


}
