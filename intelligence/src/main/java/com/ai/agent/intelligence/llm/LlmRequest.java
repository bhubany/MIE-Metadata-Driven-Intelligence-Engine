package com.ai.agent.intelligence.llm;

import java.util.List;
import java.util.Objects;

/**
 * A completion request.
 * @param model the model to use, or {@code null} for the configured default
 * @param messages the conversation so far, oldest first
 */
public record LlmRequest(String model, List<LlmMessage> messages) {

	public LlmRequest {
		Objects.requireNonNull(messages, "messages must not be null");
		if (messages.isEmpty()) {
			throw new IllegalArgumentException("messages must not be empty");
		}
		messages = List.copyOf(messages);
	}

	public static LlmRequest of(List<LlmMessage> messages) {
		return new LlmRequest(null, messages);
	}

}
