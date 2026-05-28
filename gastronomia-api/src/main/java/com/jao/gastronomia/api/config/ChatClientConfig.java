package com.jao.gastronomia.api.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {
	
	@Bean
	public ChatClient client (ChatClient.Builder builder) {
		String assistant = """
				Eres el asistente del canal de gastronomía vasca JAO, 
				responde en español, solo hablas de temas de gastronomía vasca, si 
				te preguntas por temas no trelacionados le 
				respondes amablemente que no le puedes ayudar es esas cuestiones.
				""";
		return builder.defaultSystem(assistant).build();
	}

}
