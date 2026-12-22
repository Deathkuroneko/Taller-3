package com.programacion.taller3.langchain4j;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;

import java.util.Scanner;

@SystemMessage("""
        responde en un maxima de  5 lineas""")
interface MiChat{

    Result<String> mensaje (String mensaje);
    String chat(String chat);

}

public class ChatMemoryMain {

    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
                .logResponses(true)
                .build();

        ChatMemory memory = MessageWindowChatMemory.builder()
                .maxMessages(10).build();

        var chat = AiServices.builder(MiChat.class)
                .chatModel(chatModel)
                .chatMemory(memory)
                .build();

        Scanner scanner = new Scanner(System.in);

        while (true){
            System.out.println("mensaje");
            String userInput =  scanner.nextLine();
            if (userInput.equalsIgnoreCase("salir")){
                break;
            }

            Result<String> response = chat.mensaje(userInput);
            var texto = "tokens usados:%s contenido %s".formatted(response.tokenUsage(), response.content());

            System.out.println("asistente" + response + texto);
        }



    }

}
