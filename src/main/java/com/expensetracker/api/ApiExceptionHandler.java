package com.expensetracker.api;

import com.expensetracker.budget.InvalidDataException;
import com.expensetracker.budget.LimitConflictException;
import com.expensetracker.service.RecordNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;

@RestControllerAdvice(assignableTypes = BudgetApiController.class)
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidDataException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidData(InvalidDataException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(DateTimeParseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidMonth() {
        return new ApiError("Neteisingas mėnuo. Naudokite formatą 2026-12.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidJson() {
        return new ApiError("Neteisingi užklausos duomenys (JSON).");
    }

    @ExceptionHandler(LimitConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError limitConflict(LimitConflictException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(RecordNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError notFound(RecordNotFoundException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiError accessDenied() {
        return new ApiError("Šį veiksmą gali atlikti tik organizacijos savininkas.");
    }
}
