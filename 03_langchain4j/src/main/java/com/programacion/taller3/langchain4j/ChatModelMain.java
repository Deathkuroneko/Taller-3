package com.programacion.taller3.langchain4j;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class ChatModelMain {

    final static String BASE_URL = "https://api.groq.com/openai/v1";
    final static String KEY = System.getenv("GROQ_API_KEY");
    //final static String MODEL = "openai/gpt-oss-120b";
    final static String MODEL = "qwen/qwen3.8-27b";

    static void main() {

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .logRequests(true)
                .logResponses(true)
                .build();

        var respuesta = chatModel.chat("¿Que es la vida?");

        System.out.println(respuesta);

    }
}
