package com.productcatalogservice.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.configurers.provisioning.UserDetailsManagerConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	@Bean
	public UserDetailsService userDetailsService() {
		UserDetails admin = User.withUsername("Prakash")
				.password("{noop}Prakash1")
				.roles("ADMIN")
				.build();
		UserDetails user = User.withUsername("Ravi")
				.password("{noop}Ravi1")
				.roles("USER")
				.build();
		return new InMemoryUserDetailsManager(admin, user);
	}
}
