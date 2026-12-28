package com.hulkhiretech.payment.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class AppConfig {
    // @Bean
    // public RestClient restClient(RestClient.Builder builder) {
    //     return builder.build();
    // }

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("HMAC",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("HMAC-Signature")));
    }

   @Bean
   @LoadBalanced
   public RestClient.Builder loadBalancedRestClientBuilder() {
       return RestClient.builder();
   }
   @Bean
   public RestClient restClient(@Autowired RestClient.Builder builder) {
       return builder.build();
   }


}