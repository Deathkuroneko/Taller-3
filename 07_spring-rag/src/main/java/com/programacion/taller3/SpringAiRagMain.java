package com.programacion.taller3;

import io.qdrant.client.PointIdFactory;
import io.qdrant.client.ValueFactory;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class SpringAiRagMain {

    static void main(String[] args) throws Exception{
        System.setProperty("PYTORCH_FLAVOR", "cpu");
        SpringApplication.run(SpringAiRagMain.class, args);
        //test();
    }

    @Bean
    public CommandLineRunner runner(){
        return args -> {
            System.out.println("ejemplo");
            InputStream pdfInputStream = new FileInputStream("C:\\Users\\death\\Downloads\\2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf");
            Resource pdfResource = new InputStreamResource(pdfInputStream);
            PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);
            List<Document> documents = reader.get();
//        if (!documents.isEmpty()) {
//            System.out.println("numeros de coucmentos leidos: " + documents.size());
//            System.out.println("documents content:");
//            System.out.println(documents.getFirst().getText());
//        }

            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .build();
            List<Document> customChunks = splitter.apply(documents);

//            System.out.println("Number of custom chunks: " + customChunks.size());
//
//            // Mostrar el contenido del primer chunk
//            System.out.println();
//            var chunk0 = customChunks.get(0);
//
//            System.out.println("Chunk 0 content: ");
//            System.out.println(chunk0.getMetadata());
//            System.out.println(chunk0.getText());

            //--embeddings + Qdrant
            try (
                    TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL);
                    QdrantClient client = new QdrantClient(
                            QdrantGrpcClient.newBuilder("localhost", 6334, false).build()
                    )
            ) {
                embeddingModel.setModelResource("classpath:Modelos/multilingual-e5-small.onnx");
                embeddingModel.setTokenizerResource("classpath:Modelos/multilingual-e5-small.json");
                embeddingModel.afterPropertiesSet();

                var textos = customChunks.stream()
                        .map(Document::getText)
                        .toList();

                EmbeddingResponse response = embeddingModel.embedForResponse(textos);
                System.out.println("Number of embeddings generated: " + response.getResults().size());

                int index = 1;
                for (var it : response.getResults()) {
                    var vector = it.getOutput();

                    // insertar en la DB
                    var puntos = List.of(
                            Points.PointStruct.newBuilder()
                                    .setId(PointIdFactory.id(index))
                                    .setVectors(VectorsFactory.vectors(vector))
                                    .putAllPayload(Map.of(
                                            "text", ValueFactory.value(textos.get(index - 1))
                                    ))
                                    .build()
                    );
                    client.upsertAsync("test-rag", puntos).get();
                    index++;
                }

                System.out.println("Insertados en Qdrant: " + (index - 1));
            }


        };
    }

}
