package com.jao.recetas.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter; // <- Asegúrate de añadir esta importación
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor @Slf4j
public class VectorDbInitializer implements CommandLineRunner {
    @Value("classpath:documents/recetas-cocina-italiana-web.pdf")
    //@Value("classpath:documents/200-recetas-ultrarrapidas.pdf")
    private Resource pdfResource;

    @Value("${spring.ai.vectorstore.pgvector.table-name}")
    private String tableName;

    private final JdbcTemplate jdbcTemplate;
    private final VectorStore vectorStore;

    private long countRows() {
        String sql = "select count(*) from " + this.tableName;
        Long nRows = this.jdbcTemplate.queryForObject(sql, Long.class);
        return nRows != null ? nRows : 0;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("VectorDbInitializer:::RUN Se verifica si es necesario cargar los documentos en la base de datos");

        if (this.countRows() > 0) {
            log.info("No es necesario inicializar la base de datos");
            return;
        }

        log.info("Se inicia la carga de los documentos en la base datos");

        PdfDocumentReaderConfig readerConfig = PdfDocumentReaderConfig.builder()
                .withPageExtractedTextFormatter(
                        ExtractedTextFormatter.builder()
                                .withNumberOfBottomTextLinesToDelete(0)
                                .withNumberOfTopTextLinesToDelete(0)
                                .build()
                )
                .withPagesPerDocument(1)
                .build();

        PagePdfDocumentReader documentReader = new PagePdfDocumentReader(this.pdfResource, readerConfig);
        
     // 1. Extraemos las páginas originales del documento PDF y limpiamos el byte nulo de raíz
        List<Document> rawDocuments = documentReader.get().stream()
                .map(doc -> {
                    String contenidoLimpio = doc.getFormattedContent().replace("\u0000", "");
                    return new Document(doc.getId(), contenidoLimpio, doc.getMetadata());
                })
                .toList();

        log.info("Se han leído {} páginas del PDF limpias de bytes nulos.", rawDocuments.size());

        // 2. Fragmentamos el contenido limpio (Los fragmentos resultantes ya no tendrán el error 0x00)
        TokenTextSplitter textSplitter = new TokenTextSplitter(
            200, 10, 5, 50000, true, 
            java.util.List.of('.', ',', ';', ' ', '\n', '\r', '\t', '-', ':', '¿', '?', '¡', '!')
        );
        List<Document> splitDocuments = textSplitter.split(rawDocuments);
        log.info("El documento se ha dividido exitosamente en {} fragmentos óptimos.", splitDocuments.size());

        // 3. Envío controlado por lotes
        int batchSize = 10;
        for (int i = 0; i < splitDocuments.size(); i += batchSize) {
            int end = Math.min(i + batchSize, splitDocuments.size());
            List<Document> batch = splitDocuments.subList(i, end);
            
            log.info("Indexando en Postgres: lote de fragmentos del {} al {}...", i, end);
            this.vectorStore.accept(batch);
        }

        log.info("¡Se ha cargado el documento en la base de datos con éxito!");
        log.info("¡Se ha cargado el documento en la base de datos con éxito!");
    }
}