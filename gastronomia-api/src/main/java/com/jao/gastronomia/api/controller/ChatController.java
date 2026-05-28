package com.jao.gastronomia.api.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.jao.gastronomia.api.dto.ChatFullResponse;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/chatGastronomia")
public class ChatController {
	
	private final ChatClient.Builder client;
	private final WebClient webClient;

	@Value("${huggingface.model-url}")
	private String huggingFaceUrl;

	// Constructor manual para inyectar Gemini y configurar el cliente WebClient para las imágenes
	public ChatController(ChatClient.Builder client, WebClient.Builder webClientBuilder, 
			@Value("${huggingface.api-key}") String hfApiKey) {
		this.client = client;
		this.webClient = webClientBuilder
				.defaultHeader("Authorization", "Bearer " + hfApiKey)
				.build();
	}

	@GetMapping
	public String chat (@RequestParam String message) {
		return client.build().prompt().user(message).call().content();
	}
	
	@GetMapping("/full")
	public ChatFullResponse chatFullResponse (@RequestParam String message) {
		ChatResponse response = client.build().prompt().user(message).call().chatResponse();
		
		String text = response.getResult().getOutput().getText();
		long proptTokens = response.getMetadata().getUsage().getPromptTokens();
		long completionTokens = response.getMetadata().getUsage().getCompletionTokens();
		long totalTokens= response.getMetadata().getUsage().getTotalTokens();
		
		return new ChatFullResponse(text,proptTokens,completionTokens,totalTokens);
	}
	
	@GetMapping(value ="/stream", produces = "text/event-stream")
	public Flux<String> chatStream(@RequestParam String message){
		return client.build().prompt().user(message).stream().content();
	}
	
	// ENDPOINT DE IMÁGENES 100% GRATUITO
	// Al usar Webflux, devolvemos un Mono<byte[]> de forma reactiva y súper rápida
	/*
	 * @GetMapping(value = "/imagen", produces = MediaType.IMAGE_PNG_VALUE) public
	 * Mono<byte[]> generarImagenGratis(@RequestParam String message) {
	 * 
	 * // Cuerpo de la petición JSON requerido por Hugging Face Map<String, Object>
	 * body = Map.of("inputs", message);
	 * 
	 * return webClient.post() .uri(huggingFaceUrl)
	 * .contentType(MediaType.APPLICATION_JSON) .bodyValue(body) .retrieve()
	 * .bodyToMono(byte[].class); // El modelo nos devuelve directamente los bytes
	 * de la imagen PNG }
	 */
	@GetMapping(value = "/imagen", produces = MediaType.IMAGE_PNG_VALUE)
	public Mono<byte[]> generarImagenGratis(@RequestParam String message) {
	    // Pollinations genera la imagen directamente pasándole el texto al final de la URL
	    return webClient.get()
	            .uri(huggingFaceUrl + message)
	            .retrieve()
	            .bodyToMono(byte[].class);
	}
}