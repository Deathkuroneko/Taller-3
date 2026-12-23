package com.programacion.taller3;

import com.pgvector.PGvector;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.transformers.TransformersEmbeddingModel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class VectorStoreSearchMain {

    static float[] embedd(String text) throws Exception {
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL)) {
            embeddingModel.setModelResource("classpath:Modelos/multilingual-e5-small.onnx");
            embeddingModel.setTokenizerResource("classpath:Modelos/multilingual-e5-small.json");
            embeddingModel.afterPropertiesSet();

            EmbeddingResponse response = embeddingModel.embedForResponse(List.of(text));
            return response.getResults().getFirst().getOutput();
        }
    }

    static void main(String[] args) throws Exception {
        System.setProperty("PYTORCH_FLAVOR", "cpu");

        String textToSearch = "cual es el periodo extraordinario";
        float[] point = embedd(textToSearch);

        String sql = """
                SELECT text, 1 - (embedding <=> ?) AS score
                FROM test_rag
                ORDER BY embedding <=> ?
                LIMIT 3
                """;

        try (Connection conn = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5433/rag", "rag", "rag"
        )) {
            PGvector.addVectorType(conn);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                PGvector queryVector = new PGvector(point);
                ps.setObject(1, queryVector);
                ps.setObject(2, queryVector);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        System.out.println("----------------------------------------");
                        System.out.println("Score: " + rs.getDouble("score"));
                        System.out.println("Text: " + rs.getString("text"));
                    }
                }
            }
        }
    }
}