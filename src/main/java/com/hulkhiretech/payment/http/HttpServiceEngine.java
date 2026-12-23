package com.hulkhiretech.payment.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class HttpServiceEngine {
    private final RestClient restClient;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        log.info("Received HTTP request in HttpServiceEngine: {} {}", request.getMethod(), request.getUrl());

        try {
            ResponseEntity<String> httpResponse = restClient.method(request.getMethod())
                .uri(request.getUrl())
                .headers(headers -> headers.addAll(request.getHeaders()))
                .body(request.getBody())
                .retrieve()
                .toEntity(String.class);

            log.info("HttpServiceEngine: HTTP call completed with status {}", httpResponse.getStatusCode());
            return httpResponse;
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("HttpServiceEngine: Http Client Error Occured:  ",e);
            log.error("HttpServiceEngine: Response body: {}", e.getResponseBodyAsString());
            
            HttpStatus statusCode = (HttpStatus)e.getStatusCode();
            if (statusCode == HttpStatus.SERVICE_UNAVAILABLE || statusCode == HttpStatus.GATEWAY_TIMEOUT){
            throw new ValidationException(
                            ErrorCodeEnum.HTTP_SERVICE_FAILED.getErrorCode(),
                            ErrorCodeEnum.HTTP_SERVICE_FAILED.getErrorMessage(),
                            statusCode);
            }
            return new ResponseEntity<>(
                        e.getResponseBodyAsString(),
                        e.getResponseHeaders(),
                        e.getStatusCode());                
        } catch (Exception exception) {
            log.error("HttpServiceEngine: HTTP call failed for {} {}",
                request.getMethod(), request.getUrl(), exception);
            throw new ValidationException(
                ErrorCodeEnum.GENERIC_ERROR.getErrorCode(),
                ErrorCodeEnum.GENERIC_ERROR.getErrorMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}
