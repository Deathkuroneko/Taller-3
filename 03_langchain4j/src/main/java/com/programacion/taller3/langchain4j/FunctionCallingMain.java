package com.programacion.taller3.langchain4j;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;

import java.time.LocalDateTime;

class MisHerramientas{

    @Tool("Obtiene fehca y hora actual")
    String obtenerHoraFecha(){
        return LocalDateTime.now().toString();
    }



}

interface ElAsistente{

    @SystemMessage("""
            Usa la herramientas disponibles""")
    String chat(String message);

}

public class FunctionCallingMain {

    static void main() {

        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
                .logResponses(true)
                .build();


        var asistente =  AiServices.builder(ElAsistente.class)
                .chatModel(chatModel)
                .tools(new MisHerramientas().obtenerHoraFecha())
                .build();

        var respuesta = asistente.chat("que hora es: y colocala en un formato mas formal o segmentado q se distinga correctamente");

        System.out.println(respuesta);


    }
}
