package com.programacion.taller3;


import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.QueryFactory;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.transformers.TransformersEmbeddingModel;

import java.util.List;


public class VectorStoreSearchMain {

    static float[] embedd (String text) throws Exception {
        try (
                TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL);
        ) {
            embeddingModel.setModelResource("classpath:Modelos/multilingual-e5-small.onnx");
            embeddingModel.setTokenizerResource("classpath:Modelos/multilingual-e5-small.json");
            embeddingModel.afterPropertiesSet();

            var textos = List.of(text);

            EmbeddingRequest request = new EmbeddingRequest(textos, null);

            EmbeddingResponse response = embeddingModel.call(request);

            return response.getResults().getFirst().getOutput();

        }
    }

    static void main() throws Exception {
        System.setProperty("PYTORCH_FLAVOR", "cpu");
        QdrantClient client = new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build()
        );

        String textToSearch = "cual es el periodo extraordinario";

        float[] point = embedd(textToSearch);

        var querySpec = Points.QueryPoints.newBuilder()
                .setCollectionName("test-rag")
                .setLimit(3)
                .setQuery(QueryFactory.nearest(point))
                .setWithPayload(
                        Points.WithPayloadSelector.newBuilder()
                                .setEnable(true)
                                .build()
                )
                .build();

        List<Points.ScoredPoint> searchResult = client.queryAsync(querySpec)
                .get();

        for (var it : searchResult) {
            var metadata = it.getPayloadMap();

            System.out.println("----------------------------------------");
            System.out.println("Score: " + it.getScore());
            System.out.println("Text: " + metadata.get("text"));
        }
    }

}
