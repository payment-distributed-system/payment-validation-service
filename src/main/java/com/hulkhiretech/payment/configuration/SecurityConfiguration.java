package com.hulkhiretech.payment.configuration;

import com.hulkhiretech.payment.security.HMACFilter;
import com.hulkhiretech.payment.security.ExceptionHandlerFilterHey;
import com.hulkhiretech.payment.service.HmacSha256Service;
import com.hulkhiretech.payment.util.JsonUtil;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.DisableEncodeUrlFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    //create a method to configure the security settings for the application
	private HmacSha256Service hmacSha256Service;
	private JsonUtil jsonUtil;
	SecurityConfiguration(HmacSha256Service hmacSha256Service, JsonUtil jsonUtil){
		this.hmacSha256Service=hmacSha256Service;
		this.jsonUtil=jsonUtil;
	}
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		http
		.csrf(csrf -> csrf.disable())
		.securityMatcher("/v1/payments/**")
		.authorizeHttpRequests(authorize ->
			authorize
				.anyRequest().authenticated()
		)
		.addFilterBefore(
				new ExceptionHandlerFilterHey(jsonUtil),
				DisableEncodeUrlFilter.class)
		.addFilterAfter(new HMACFilter(hmacSha256Service, jsonUtil), LogoutFilter.class)
		.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
	}
}
