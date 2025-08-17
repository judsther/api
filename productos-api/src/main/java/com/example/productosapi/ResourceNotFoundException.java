package com.example.productosapi;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String recurso, Object id) {
        super(recurso + " con id " + id + " no encontrado");
    }
}
