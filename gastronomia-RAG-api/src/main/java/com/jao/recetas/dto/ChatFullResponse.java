package com.jao.recetas.dto;

public record ChatFullResponse(
		String content,
		Long proptTokens,
		Long completionTokens,
		Long totalTokens) {
	
}
