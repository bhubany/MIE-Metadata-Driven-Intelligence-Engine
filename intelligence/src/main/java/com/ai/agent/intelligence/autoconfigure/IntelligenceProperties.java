package com.ai.agent.intelligence.autoconfigure;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Settings under {@code intelligence.*}.
 * @param enabled whether the intelligence auto-configuration is active
 * @param llm settings shared by LLM providers
 */
@ConfigurationProperties("intelligence")
public record IntelligenceProperties(@DefaultValue("true") boolean enabled, @DefaultValue Llm llm) {

	/**
	 * @param apiKey provider API key; read it from the environment, never commit it
	 * @param model default model when a request does not name one
	 * @param timeout upper bound for a single completion
	 */
	public record Llm(String apiKey, String model, @DefaultValue("60s") Duration timeout) {

	}

}
