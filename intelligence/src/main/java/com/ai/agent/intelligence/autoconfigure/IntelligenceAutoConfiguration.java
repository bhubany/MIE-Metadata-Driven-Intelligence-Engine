package com.ai.agent.intelligence.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for the intelligence module. Registered in
 * {@code META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports}, so any
 * Spring Boot app picks it up just by adding the jar.
 * <p>
 * Provider {@link com.ai.agent.intelligence.llm.LlmClient} beans go here (or in nested
 * configurations), guarded by {@code @ConditionalOnMissingBean} so applications can override them.
 */
@AutoConfiguration
@ConditionalOnBooleanProperty(name = "intelligence.enabled", matchIfMissing = true)
@EnableConfigurationProperties(IntelligenceProperties.class)
public class IntelligenceAutoConfiguration {

}
