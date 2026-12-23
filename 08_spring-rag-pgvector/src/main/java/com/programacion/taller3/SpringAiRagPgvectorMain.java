package com.programacion.taller3;

import com.pgvector.PGvector;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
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

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@SpringBootApplication
public class SpringAiRagPgvectorMain {

    static void main(String[] args) throws Exception {
        System.setProperty("PYTORCH_FLAVOR", "cpu");
        SpringApplication.run(SpringAiRagPgvectorMain.class, args);
    }

    @Bean
    public CommandLineRunner runner() {
        return args -> {
            System.out.println("ejemplo pgvector");

            InputStream pdfInputStream = new FileInputStream("C:\\Users\\death\\Downloads\\2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf");
            Resource pdfResource = new InputStreamResource(pdfInputStream);
            PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);
            List<Document> documents = reader.get();

            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .build();
            List<Document> customChunks = splitter.apply(documents);

            //--embeddings + pgvector
            try (
                    TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL);
                    Connection conn = DriverManager.getConnection(
                            "jdbc:postgresql://localhost:5433/rag", "rag", "rag"
                    )
            ) {
                // 1. Habilitar extensión y crear tabla (equivalente a crear la colección en Qdrant)
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("CREATE EXTENSION IF NOT EXISTS vector");
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS test_rag (
                                id INT PRIMARY KEY,
                                text TEXT,
                                embedding vector(384)
                            )
                            """);
                }
                PGvector.addVectorType(conn);

                // 2. Cargar modelo local y generar embeddings
                embeddingModel.setModelResource("classpath:Modelos/multilingual-e5-small.onnx");
                embeddingModel.setTokenizerResource("classpath:Modelos/multilingual-e5-small.json");
                embeddingModel.afterPropertiesSet();

                var textos = customChunks.stream()
                        .map(Document::getText)
                        .toList();

                EmbeddingResponse response = embeddingModel.embedForResponse(textos);
                System.out.println("Number of embeddings generated: " + response.getResults().size());

                // 3. Insertar en la DB (ON CONFLICT actúa igual que el upsert de Qdrant)
                String sql = """
                        INSERT INTO test_rag (id, text, embedding)
                        VALUES (?, ?, ?)
                        ON CONFLICT (id) DO UPDATE
                        SET text = EXCLUDED.text, embedding = EXCLUDED.embedding
                        """;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    int index = 1;
                    for (var it : response.getResults()) {
                        var vector = it.getOutput();

                        ps.setInt(1, index);
                        ps.setString(2, textos.get(index - 1));
                        ps.setObject(3, new PGvector(vector));
                        ps.executeUpdate();
                        index++;
                    }
                    System.out.println("Insertados en pgvector: " + (index - 1));
                }
            }
        };
    }
}