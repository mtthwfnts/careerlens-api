package com.careerlens.careerlens_api.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(
						"/swagger-ui.html",
						"/swagger-ui/**",
						"/api-docs",
						"/api-docs/**",
						"/actuator/health",
						"/actuator/health/**",
						"/actuator/info",
						"/actuator/metrics",
						"/actuator/metrics/**"
				).permitAll()
				.anyRequest().authenticated());

		return http.build();
	}
}
