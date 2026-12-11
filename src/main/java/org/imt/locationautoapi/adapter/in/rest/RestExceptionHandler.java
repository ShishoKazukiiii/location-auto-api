package org.imt.locationautoapi.adapter.in.rest;

import org.imt.locationautoapi.domain.exception.DomainException;
import org.imt.locationautoapi.domain.exception.InvalidPeriodException;
import org.imt.locationautoapi.domain.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

@RestControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler
    public ProblemDetail handleNotFound(NotFoundException exception) {
        return refuse(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler
    public ProblemDetail handleInvalidPeriod(InvalidPeriodException exception) {
        return refuse(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler
    public ProblemDetail handleRefusal(DomainException exception) {
        return refuse(HttpStatus.CONFLICT, exception);
    }

    private ProblemDetail refuse(HttpStatus status, DomainException exception) {
        String code = exception.getClass().getSimpleName();
        LOGGER.info("Refus du domaine : {} traduite en {}", code, status.value());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setProperty("code", code);
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        LOGGER.info("Refus avant le domaine : champs invalides");
        String detail = exception.getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", ", "Champs invalides : ", "."));
        return handleExceptionInternal(
                exception, ProblemDetail.forStatusAndDetail(status, detail), headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        LOGGER.info("Refus avant le domaine : JSON illisible");
        String detail = "JSON illisible : types ou dates incorrects (format attendu AAAA-MM-JJ).";
        return handleExceptionInternal(
                exception, ProblemDetail.forStatusAndDetail(status, detail), headers, status, request);
    }
}
