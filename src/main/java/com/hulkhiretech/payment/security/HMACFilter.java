package com.hulkhiretech.payment.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HMACFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest servletRequest, HttpServletResponse servletResponse,
            FilterChain filterChain)
            throws ServletException, IOException {
        log.info(">> in HMACFilter ");
        log.info("Request received: {}", servletRequest.getRequestURI());
        //recieved the incoming HMAC signature from the request header
        String incomingHmacSignature = servletRequest.getHeader("Hmac-Signature");
        log.info("Incoming HMAC signature: {}", incomingHmacSignature);

       SecurityContext context = SecurityContextHolder.createEmptyContext();
			
			HmacAuthenticationToken authentication =
			        new HmacAuthenticationToken(
			                "MERCHANT",
			                null,
			                Collections.emptyList());
			authentication.setDetails(incomingHmacSignature);
			
			context.setAuthentication(authentication);
			SecurityContextHolder.setContext(context);

            
        filterChain.doFilter(servletRequest, servletResponse);

        log.info("<< out HMACFilter ");

    }
}
