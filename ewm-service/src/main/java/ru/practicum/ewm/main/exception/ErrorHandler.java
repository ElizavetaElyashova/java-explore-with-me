package ru.practicum.ewm.main.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@RestControllerAdvice
public class ErrorHandler {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleNotValid(MethodArgumentNotValidException e) {
        return ApiError.builder()
                .errors(e.getAllErrors().toString())
                .message(e.getMessage())
                .reason("Неверный запрос.")
                .status(HttpStatus.BAD_REQUEST.name())
                .timestamp(LocalDateTime.now().format(formatter))
                .build();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiError handleForbidden(AccessForbiddenException e) {
        return ApiError.builder()
                .errors(Arrays.toString(e.getStackTrace()))
                .message(e.getMessage())
                .reason("Доступ запрещен.")
                .status(HttpStatus.FORBIDDEN.name())
                .timestamp(LocalDateTime.now().format(formatter))
                .build();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleConflict(ConflictException e) {
        return ApiError.builder()
                .errors(Arrays.toString(e.getStackTrace()))
                .message(e.getMessage())
                .reason("Условия не выполнены.")
                .status(HttpStatus.CONFLICT.name())
                .timestamp(LocalDateTime.now().format(formatter))
                .build();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(NotFoundException e) {
        return ApiError.builder()
                .errors(Arrays.toString(e.getStackTrace()))
                .message(e.getMessage())
                .reason("Сущность не найдена.")
                .status(HttpStatus.NOT_FOUND.name())
                .timestamp(LocalDateTime.now().format(formatter))
                .build();
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.I_AM_A_TEAPOT)
    public ApiError handle(HttpServerErrorException.InternalServerError e) {
        return ApiError.builder()
                .errors(Arrays.toString(e.getStackTrace()))
                .message(e.getMessage())
                .reason("чайник")
                .status(HttpStatus.NOT_FOUND.name())
                .timestamp(LocalDateTime.now().format(formatter))
                .build();
    }
}
