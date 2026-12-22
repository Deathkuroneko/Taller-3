package com.programacion.taller3.langchain4j.utils;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

@SystemMessage("Eres un asistente de programacion que responde preguntas, usa Latino , responde con un maximo de  5 lineas")
public interface AsistenteProgramacion {

    String ResponderPregunta(String pregunta);

    @UserMessage("""
            responde la pregunta {{pregunta}}
            sino sabes mienteme como ella
            Contexto:
            {{contexto}}
            """)
    String consultar(@V("pregunta") String pregunta, @V("contexto") String contexto);

}
