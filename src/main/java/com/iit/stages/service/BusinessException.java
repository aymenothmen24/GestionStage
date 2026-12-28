package com.iit.stages.service;

/** Lancée quand une règle métier n'est pas respectée. Le message est affiché à l'utilisateur. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
