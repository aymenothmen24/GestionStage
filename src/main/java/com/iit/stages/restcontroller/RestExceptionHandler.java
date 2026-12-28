package com.iit.stages.restcontroller;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.iit.stages.dto.ErrorDto;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.ResourceNotFoundException;

// Transforme les erreurs de l'API en JSON.
// Limité au package restcontroller : les pages Thymeleaf ne sont pas concernées.
@RestControllerAdvice(basePackages = "com.iit.stages.restcontroller")
public class RestExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto handleNotFound(ResourceNotFoundException exception) {
        return new ErrorDto(exception.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleBusinessError(BusinessException exception) {
        return new ErrorDto(exception.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorDto handleAccessDenied() {
        return new ErrorDto("Vous n'avez pas accès à ces données");
    }

    // Une annotation de validation du DTO n'est pas respectée : on renvoie le premier message
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleInvalidData(MethodArgumentNotValidException exception) {
        return new ErrorDto(exception.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleUnreadableJson() {
        return new ErrorDto("Les données envoyées sont incorrectes");
    }
}
