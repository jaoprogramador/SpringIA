package com.jao.gastronomia.api.dto;

public record ChatFullResponse(
		String content,
		Long proptTokens,
		Long completionTokens,
		Long totalTokens) {
	
}
