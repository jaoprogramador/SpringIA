package com.jao.gastronomia.api.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jao.gastronomia.api.dto.ChatFullResponse;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/chatGastronomia")
@RequiredArgsConstructor
public class ChatController {
	
	//private final ChatClient client = null;
	private final ChatClient.Builder client;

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
	
}
	
	

