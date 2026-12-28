package com.iit.stages.restcontroller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.iit.stages.dto.ErrorDto;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.ResourceNotFoundException;

/** Transforme les erreurs de l'API en réponse JSON. Les pages Thymeleaf ne sont pas concernées. */
@RestControllerAdvice(basePackageClasses = RestExceptionHandler.class)
public class RestExceptionHandler {

    // 400 : un champ du DTO ne respecte pas ses règles (@NotBlank, @Email...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleInvalidFields(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            // Un seul message par champ
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return new ErrorDto("Certains champs sont incorrects", fieldErrors);
    }

    // 400 : JSON illisible, ou texte à la place d'un nombre. Le message technique n'est pas envoyé.
    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleUnreadableRequest(Exception exception) {
        return new ErrorDto("Les données envoyées sont incorrectes");
    }

    // 403 : l'utilisateur est connecté, mais ce stage ne le concerne pas
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorDto handleAccessDenied(AccessDeniedException exception) {
        return new ErrorDto(exception.getMessage());
    }

    // 404 : l'élément n'existe pas
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto handleNotFound(ResourceNotFoundException exception) {
        return new ErrorDto(exception.getMessage());
    }

    // 409 : la demande est correcte, mais une règle métier la refuse
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorDto handleBusinessRule(BusinessException exception) {
        return new ErrorDto(exception.getMessage());
    }
}
