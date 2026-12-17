package com.reto.cuentas.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest req) {

        return build(HttpStatus.NOT_FOUND,
                ex.getMessage(), req, List.of());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(
            BusinessException ex,
            HttpServletRequest req) {

        return build(HttpStatus.CONFLICT,
                ex.getMessage(), req, List.of());
    }

    @ExceptionHandler(SaldoNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> handleSaldo(
            SaldoNoDisponibleException ex,
            HttpServletRequest req) {

        return build(HttpStatus.UNPROCESSABLE_ENTITY,
                ex.getMessage(), req, List.of());
    }

    @ExceptionHandler({
            ObjectOptimisticLockingFailureException.class,
            PessimisticLockingFailureException.class
    })
    public ResponseEntity<ErrorResponse> handleConcurrency(
            Exception ex,
            HttpServletRequest req) {

        log.warn("Conflicto de concurrencia en {}",
                req.getRequestURI());

        return build(
                HttpStatus.CONFLICT,
                "Conflicto de concurrencia al modificar la cuenta",
                req,
                List.of());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            BadRequestException ex,
            HttpServletRequest req) {

        return build(HttpStatus.BAD_REQUEST,
                ex.getMessage(), req, List.of());
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> handleParams(
            Exception ex,
            HttpServletRequest req) {

        return build(
                HttpStatus.BAD_REQUEST,
                "Parámetros de consulta no válidos o incompletos",
                req,
                List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest req) {

        List<String> details = ex.getBindingResult()
                .getFieldErrors().stream()
                .map(fe -> fe.getField() + ": "
                        + fe.getDefaultMessage())
                .sorted()
                .toList();

        return build(
                HttpStatus.BAD_REQUEST,
                "Datos de entrada no válidos",
                req,
                details);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleMethodValidation(
            HandlerMethodValidationException ex,
            HttpServletRequest req) {

        if (ex.isForReturnValue()) {
            log.error("Error de validación de respuesta en {}",
                    req.getRequestURI());

            return build(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Ocurrió un error interno, intente más tarde",
                    req,
                    List.of());
        }

        List<String> details = ex.getParameterValidationResults()
                .stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> result.getMethodParameter()
                                .getParameterName() + ": "
                                + error.getDefaultMessage()))
                .sorted()
                .toList();

        return build(
                HttpStatus.BAD_REQUEST,
                "Parámetros de entrada no válidos",
                req,
                details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraint(
            ConstraintViolationException ex,
            HttpServletRequest req) {

        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getPropertyPath() + ": "
                        + v.getMessage())
                .sorted()
                .toList();

        return build(
                HttpStatus.BAD_REQUEST,
                "Datos de entrada no válidos",
                req,
                details);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ErrorResponse> handleUnreadable(
            Exception ex,
            HttpServletRequest req) {

        log.warn("Solicitud no válida en {}",
                req.getRequestURI());

        return build(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos o formatos no válidos",
                req,
                List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest req) {

        log.warn("Violación de integridad en {}",
                req.getRequestURI());

        return build(
                HttpStatus.CONFLICT,
                "La operación viola una restricción de datos",
                req,
                List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethod(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest req) {

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(ex.getHeaders())
                .body(ErrorResponse.of(
                        HttpStatus.METHOD_NOT_ALLOWED.value(),
                        HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase(),
                        "Método HTTP no permitido",
                        req.getRequestURI(),
                        List.of()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(
            NoResourceFoundException ex,
            HttpServletRequest req) {

        return build(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                req,
                List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex,
            HttpServletRequest req) {

        log.error("Error no controlado en {}",
                req.getRequestURI(), ex);

        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno, intente más tarde",
                req,
                List.of());
    }

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status,
            String message,
            HttpServletRequest req,
            List<String> details) {

        return ResponseEntity.status(status)
                .body(ErrorResponse.of(
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        req.getRequestURI(),
                        details));
    }
}