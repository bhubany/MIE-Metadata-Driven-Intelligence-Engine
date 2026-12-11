package com.ai.agent.intelligence.llm;

/**
 * Callbacks for a streaming completion. {@link #onToken} may be called many times, followed by
 * exactly one call to {@link #onComplete} or {@link #onError}. No callbacks follow a cancel.
 */
public interface LlmStreamListener {

	void onToken(String token);

	void onComplete();

	void onError(Throwable error);

}
