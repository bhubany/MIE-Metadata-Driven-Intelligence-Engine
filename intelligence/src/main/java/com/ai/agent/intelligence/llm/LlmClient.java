package com.ai.agent.intelligence.llm;

/**
 * Provider-neutral entry point to a large language model.
 * <p>
 * Implementations must not block the calling thread: start the upstream call asynchronously,
 * push tokens to the listener as they arrive, and return a handle the caller can use to cancel.
 */
public interface LlmClient {

	/**
	 * Starts streaming a completion for the given request.
	 * @param request the prompt and options
	 * @param listener receives tokens, then exactly one of completion or error
	 * @return a handle that cancels the upstream request
	 */
	LlmStream stream(LlmRequest request, LlmStreamListener listener);

}
