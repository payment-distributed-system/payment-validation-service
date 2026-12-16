package com.hulkhiretech.payment.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.hulkhiretech.payment.service.HmacSha256Service;
import com.hulkhiretech.payment.util.JsonUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HMACFilter extends OncePerRequestFilter {
    private HmacSha256Service hmacSha256Service;
    private JsonUtil jsonUtil;
    public HMACFilter(HmacSha256Service hmacSha256Service, JsonUtil jsonUtil) {
        this.hmacSha256Service=hmacSha256Service;
        this.jsonUtil=jsonUtil;

    }


    @Override
    protected void doFilterInternal(HttpServletRequest servletRequest, HttpServletResponse servletResponse,
            FilterChain filterChain)
            throws ServletException, IOException {
        log.info(">> in HMACFilter ");
        log.info("Request received: {}", servletRequest.getRequestURI());
        //recieved the incoming HMAC signature from the request header
        String incomingHmacSignature = servletRequest.getHeader("Hmac-Signature");
        log.info("Incoming HMAC signature: {}", incomingHmacSignature);
        //recieved the incoming request body
        WrapperRequest wrappedRequest =
                new WrapperRequest(servletRequest);
        String requestBody = wrappedRequest.getReader().lines()
                .reduce("", (accumulator, actual) -> accumulator + actual);
        log.info("Incoming request body: {}", requestBody);

    
        Object preparedRequestBody = jsonUtil.prepareJsonObject(requestBody);
        log.info("Prepared request body: {}", preparedRequestBody);



        //verify the Hmac signature from here
        hmacSha256Service.verifySignature(preparedRequestBody, incomingHmacSignature);
        
        setAuthenticationContext(wrappedRequest, incomingHmacSignature);

            
        filterChain.doFilter(wrappedRequest, servletResponse);

        log.info("<< out HMACFilter ");

    }

    private void setAuthenticationContext(
            WrapperRequest wrappedRequest,
            String incomingHmacSignature) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        HmacAuthenticationToken authentication =
                new HmacAuthenticationToken(
                        "MERCHANT",
                        null,
                        Collections.emptyList());
        authentication.setDetails(incomingHmacSignature);

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

}
