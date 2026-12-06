package com.bookengine.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.bookengine.resource.ResourceNameAlreadyExistsException;
import com.bookengine.resource.ResourceNotFoundException;
import com.bookengine.service.ServiceNotFoundException;
import com.bookengine.tenant.TenantNotFoundException;
import com.bookengine.tenant.TenantSlugAlreadyExistsException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // ---------- 404 ----------
    @ExceptionHandler({
        TenantNotFoundException.class,
        ServiceNotFoundException.class,
        ResourceNotFoundException.class
    })
    public ProblemDetail handleNotFound(RuntimeException exception) {
        return problem(HttpStatus.NOT_FOUND, "Not Found", exception.getMessage());
    }

    // ---------- 409 ----------
    @ExceptionHandler({
        TenantSlugAlreadyExistsException.class,
        ResourceNameAlreadyExistsException.class
    })
    public ProblemDetail handleConflict(RuntimeException exception) {
        return problem(HttpStatus.CONFLICT, "Conflict", exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(
            DataIntegrityViolationException exception
    ) {
        return problem(HttpStatus.CONFLICT, "Conflict",
            "The operation conflicts with existing data");
    }

    // ---------- 400 ----------
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
            errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Bad Request", "Validation failed");
        pd.setProperty("errors", errors);

        return handleExceptionInternal(exception, pd, headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Bad Request",
            "Invalid value for parameter '" + exception.getName() + "'");
    }

    // JSON illeggibile o body mancante: già gestito dalla classe padre
    // (HttpMessageNotReadableException -> 400 ProblemDetail).

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}