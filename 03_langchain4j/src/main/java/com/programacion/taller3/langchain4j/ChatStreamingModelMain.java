package com.programacion.taller3.langchain4j;

import com.programacion.taller3.langchain4j.utils.*;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

import java.util.concurrent.atomic.AtomicInteger;

public class ChatStreamingModelMain {

    static void main() throws Exception {
        var chatModel = OpenAiStreamingChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
                .logResponses(true)
                .build();

        var count = new AtomicInteger(1);

        chatModel.chat("La vida es buena?", new MyStreamingChatResponse());

        while(count.get() > 0){

        }
    }
}
