package com.ai.agent.intelligence.autoconfigure;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class IntelligenceAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(IntelligenceAutoConfiguration.class));

	@Test
	void bindsDefaults() {
		this.contextRunner.run((context) -> {
			IntelligenceProperties properties = context.getBean(IntelligenceProperties.class);
			assertThat(properties.enabled()).isTrue();
			assertThat(properties.llm().timeout()).isEqualTo(Duration.ofSeconds(60));
			assertThat(properties.llm().model()).isNull();
		});
	}

	@Test
	void bindsCustomValues() {
		this.contextRunner.withPropertyValues("intelligence.llm.model=test-model", "intelligence.llm.timeout=5s")
			.run((context) -> {
				IntelligenceProperties properties = context.getBean(IntelligenceProperties.class);
				assertThat(properties.llm().model()).isEqualTo("test-model");
				assertThat(properties.llm().timeout()).isEqualTo(Duration.ofSeconds(5));
			});
	}

	@Test
	void backsOffWhenDisabled() {
		this.contextRunner.withPropertyValues("intelligence.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(IntelligenceProperties.class));
	}

}
