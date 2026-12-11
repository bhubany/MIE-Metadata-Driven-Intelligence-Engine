package com.ai.agent.intelligence.llm;

/**
 * Handle to an in-flight streaming completion.
 */
public interface LlmStream extends AutoCloseable {

	/**
	 * Cancels the upstream request. Safe to call more than once and after completion.
	 */
	void cancel();

	boolean isDone();

	@Override
	default void close() {
		cancel();
	}

}
