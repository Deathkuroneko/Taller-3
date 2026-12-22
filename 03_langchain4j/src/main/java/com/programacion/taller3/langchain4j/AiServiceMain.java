package com.programacion.taller3.langchain4j;

import com.programacion.taller3.langchain4j.utils.AsistenteProgramacion;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

public class AiServiceMain {
    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
                .logResponses(true)
                .build();

        var asistente = AiServices.create(AsistenteProgramacion.class, chatModel);

        //var respuesta = asistente.ResponderPregunta("que es un agujero negro");

        //System.out.println(respuesta);

        String contexto = """
                1. aprobar 9
                2. elejir proyecto de titulacion
                3. presentar comprobantes de pago
                4. nose""";


        var respuesta2 = asistente.consultar("Cuales son los requisitos de titulacion de la UCE", contexto);
        System.out.println(respuesta2);
    }
}
