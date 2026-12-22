package com.programacion.taller3.langchain4j;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

record Persona(String nombre, String edad, String telefono){
}

interface Extractor {
    @UserMessage("Extrae la informacion de contacto del siguiente texto: {{texto}}")
    Persona extraerInformacionContacto(@V("texto") String texto);
}

public class StructureOutputMain {

    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
                .logResponses(true)
                .build();

        var extraer = AiServices.builder(Extractor.class).chatModel(chatModel).build();

        var texto = """
            juan es una perosna que tiene  edad  10 y con contacto de 6855451""";

        var persona = extraer.extraerInformacionContacto(texto);

        System.out.println(persona);
    }

}
