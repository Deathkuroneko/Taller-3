package com.programacion.taller3.langchain4j.utils;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.PartialResponse;
import dev.langchain4j.model.chat.response.PartialResponseContext;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;

import java.util.concurrent.atomic.AtomicInteger;

public class MyStreamingChatResponse implements StreamingChatResponseHandler {

    final private AtomicInteger count;

    public MyStreamingChatResponse() {
        this.count = new AtomicInteger(1);
    }

    @Override
    public void onPartialResponse(PartialResponse partialResponse, PartialResponseContext context) {
        System.out.println(partialResponse);
        System.out.println();
    }

    @Override
    public void onCompleteResponse(ChatResponse completeResponse) {
        System.out.println();
        System.out.println("Proceso Compĺetado");
        count.getAndDecrement();
    }

    @Override
    public void onError(Throwable error) {
        error.printStackTrace();
    }
}
