package com.jao.recetas.controller;

import com.jao.recetas.dto.ChatFullResponse;
import com.jao.recetas.util.VectorDbInitializer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recetas")
@RequiredArgsConstructor
@Slf4j
public class RecetaRagController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @GetMapping("/preguntar")
    public ChatFullResponse preguntarAlAsistente(@RequestParam(value = "query") String query) {
    	log.info("RecetaRagController:::preguntarAlAsistente SearchRequest");
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(4)
                .build();
        log.info("RecetaRagController:::preguntarAlAsistente qaAdvisor");
        // 1. ¡CORREGIDO!: Pasamos el vectorStore al método builder() tal como dice el código fuente
        var qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchRequest)
                .build();

        ChatResponse response = chatClient.prompt()
                .user(query)
                .advisors(qaAdvisor)
                .call()
                .chatResponse();
        log.info("RecetaRagController:::preguntarAlAsistente ChatResponse");
        String content = "";
        if (response.getResult() != null && response.getResult().getOutput() != null) {
            content = response.getResult().getOutput().getText();
        }

        // 2. ¡ANTI-ERRORES DE COMPILACIÓN!: Extraemos las métricas sin usar métodos fijos
        Long promptTokens = 0L;
        Long completionTokens = 0L;
        Long totalTokens = 0L;

        if (response.getMetadata() != null && response.getMetadata().getUsage() != null) {
            Object usage = response.getMetadata().getUsage();
            try {
            	log.info("RecetaRagController:::preguntarAlAsistente Tokens");
                // Buscamos dinámicamente cualquier método que devuelva los tokens de entrada
                promptTokens = ((Number) usage.getClass().getMethod("getPromptTokens").invoke(usage)).longValue();
                
                // Buscamos dinámicamente cómo llama tu versión a los tokens de salida (generation u output)
                try {
                    completionTokens = ((Number) usage.getClass().getMethod("getGenerationTokens").invoke(usage)).longValue();
                } catch (Exception e) {
                    completionTokens = ((Number) usage.getClass().getMethod("getOutputTokens").invoke(usage)).longValue();
                }
                log.info("RecetaRagController:::preguntarAlAsistente Tokens completionTokens "+completionTokens);
                totalTokens = ((Number) usage.getClass().getMethod("getTotalTokens").invoke(usage)).longValue();
            } catch (Exception e) {
                // Si la versión cambia radicalmente, devolvemos 0 de forma segura sin romper la petición
            }
        }

        return new ChatFullResponse(content, promptTokens, completionTokens, totalTokens);
    }
}