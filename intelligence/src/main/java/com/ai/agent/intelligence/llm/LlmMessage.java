package com.ai.agent.intelligence.llm;

import java.util.Objects;

/**
 * One message in a prompt.
 * @param role who wrote it
 * @param content the text
 */
public record LlmMessage(Role role, String content) {

	public LlmMessage {
		Objects.requireNonNull(role, "role must not be null");
		Objects.requireNonNull(content, "content must not be null");
	}

	public static LlmMessage system(String content) {
		return new LlmMessage(Role.SYSTEM, content);
	}

	public static LlmMessage user(String content) {
		return new LlmMessage(Role.USER, content);
	}

	public static LlmMessage assistant(String content) {
		return new LlmMessage(Role.ASSISTANT, content);
	}

	public enum Role {

		SYSTEM, USER, ASSISTANT

	}

}
