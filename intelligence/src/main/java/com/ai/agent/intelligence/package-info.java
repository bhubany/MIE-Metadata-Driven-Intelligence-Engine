/**
 * Generic AI platform. Has no knowledge of the application that uses it: depend on it, never
 * the other way round. Providers implement {@link com.ai.agent.intelligence.llm.LlmClient} and
 * are registered through auto-configuration in
 * {@link com.ai.agent.intelligence.autoconfigure}.
 */
package com.ai.agent.intelligence;
