package com.iit.stages.service;

/** Lancée quand un élément demandé n'existe pas dans la base. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
