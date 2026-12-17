package com.hulkhiretech.payment.security;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.ErrorResponse;
import com.hulkhiretech.payment.util.JsonUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ExceptionHandlerFilterHey extends OncePerRequestFilter {

    private final JsonUtil jsonUtil;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            log.info("ExceptionHandlerFilter before doFilter");
            filterChain.doFilter(request, response);
            log.info("ExceptionHandlerFilter after doFilter");
        } catch (ValidationException exception) {
            log.error("ValidationException message is -> {}", exception.getMessage());
            writeErrorResponse(
                    response,
                    exception.getErrorCode(),
                    exception.getErrorMessage(),
                    exception.getHttpStatus());
        } catch (Exception exception) {
            log.error("Generic exception message is -> {}", exception.getMessage(), exception);
            writeErrorResponse(
                    response,
                    ErrorCodeEnum.GENERIC_ERROR.getErrorCode(),
                    ErrorCodeEnum.GENERIC_ERROR.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void writeErrorResponse(
            HttpServletResponse response,
            String errorCode,
            String errorMessage,
            HttpStatus status) throws IOException {
        ErrorResponse errorResponse = new ErrorResponse(errorCode, errorMessage);
        log.error("Error response code={}, message={}", errorCode, errorMessage);

        if (response.isCommitted()) {
            log.error("Cannot write exception response because the response is committed");
            return;
        }

        response.resetBuffer();
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(jsonUtil.convertObjectToJson(errorResponse));
        response.getWriter().flush();
    }
}
