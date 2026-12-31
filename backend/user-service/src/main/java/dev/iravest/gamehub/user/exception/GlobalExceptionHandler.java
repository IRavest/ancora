package dev.iravest.gamehub.user.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({UserNotFoundException.class, AddressNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex){
        return buildProblem(HttpStatus.NOT_FOUND, "Resource not found", ex.getMessage());
    }

    @ExceptionHandler({DuplicateResourceException.class})
    public ProblemDetail handleDuplicate(DuplicateResourceException ex){
        return buildProblem(HttpStatus.CONFLICT, "Duplicate Resource", ex.getMessage());

    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex){
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for(FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                "One or more fields are invalid"
        );
        problem.setProperty("errors", fieldErrors);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException ex){
        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Malformed Request",
                "Invalid JSON playload or field value"
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex){
        log.error("Unhandled exception in user-service", ex);
        return buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Interal Server Error",
                "An unexpected error ocurred"
        );
    }

    //Aux Method
    private ProblemDetail buildProblem(HttpStatus status, String title, String detail){
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
