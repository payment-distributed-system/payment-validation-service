package com.hulkhiretech.payment.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    //create a method to configure the security settings for the application
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		http
                .csrf(csrf -> csrf.disable())

                .httpBasic(Customizer.withDefaults())
                
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().authenticated())
                
                .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
	}
}
